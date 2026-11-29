"""Copia los datos del Postgres de yipshare-backend a app/src/main/assets/seed.sql (solo lectura sobre Postgres).

Uso: python3 scripts/seed_from_backend.py <codes.json> <carpeta uploads del backend>
codes.json: {short_code: codigo sqids sin guion}, generado con encodeInvCode del backend.
"""
import hashlib
import json
import os
import shutil
import subprocess
import sys

DB = "postgres://yipshare:yipshare@localhost:5432/yipshare_dev"
PASSWORD = "Yipshare1!"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")
IMAGES = os.path.join(ASSETS, "seed_images")
CATEGORIES = ["Herramientas", "Electrodomésticos", "Jardinería", "Cocina", "Limpieza", "Electrónica", "Automotriz", "Otros"]
CONDITIONS = ["excellent", "good", "medium", "bad"]
DURATIONS = [1, 2, 3, 7, 14, 30]
RATING_SCALE = 10
CREATE_LOANS_PERMISSION = "users:create.loans"


def rows(sql):
    out = subprocess.run(["psql", DB, "-Atc", f"select coalesce(json_agg(t), '[]') from ({sql}) t"],
                         check=True, capture_output=True, text=True).stdout
    return json.loads(out)


def lit(value):
    if value is None:
        return "NULL"
    if isinstance(value, bool):
        return "1" if value else "0"
    if isinstance(value, (int, float)):
        return str(value)
    # una sentencia por línea: los saltos de línea del texto van como char(10)
    text = str(value).replace("'", "''").replace("\r", "").replace("\n", "' || char(10) || '")
    return "'" + text + "'"


def pbkdf2(password):
    salt = os.urandom(16)
    return salt.hex() + ":" + hashlib.pbkdf2_hmac("sha1", password.encode(), salt, 100_000, 32).hex()


def date(timestamp):
    return None if timestamp is None else f"{timestamp[8:10]}/{timestamp[5:7]}/{timestamp[0:4]}"


def nearest_duration(days):
    return min(range(len(DURATIONS)), key=lambda i: (abs(DURATIONS[i] - days), DURATIONS[i]))


def main(codes_path, uploads):
    codes = json.load(open(codes_path))
    shutil.rmtree(IMAGES, ignore_errors=True)
    os.makedirs(IMAGES)

    def image(path):
        if not path or not path.startswith("/uploads/"):
            return None
        source = os.path.join(uploads, path.removeprefix("/uploads/"))
        if not os.path.isfile(source):
            return None
        shutil.copy(source, IMAGES)
        return "@IMG@/" + os.path.basename(source)

    ids = {}

    def local_id(uuid):
        return ids.setdefault(uuid, len(ids) + 1)

    out = []

    def insert(table, values):
        out.append(f"INSERT INTO {table} ({', '.join(values)}) VALUES ({', '.join(lit(v) for v in values.values())});")

    users = rows("select * from users order by created_at nulls first, user_id")
    used_phones = set()
    for n, u in enumerate(users, 1):
        phone = u["phone_number"]
        if not phone or not phone.startswith("+") or phone in used_phones:
            phone = f"+00000000{n:04d}"
        used_phones.add(phone)
        insert("users", {
            "user_id": local_id(u["user_id"]),
            "username": u["username"] or f"deleted_user_{n}",
            "email": u["email"] or f"deleted_user_{n}@yipshare.local",
            "phone_number": phone,
            "password_hash": pbkdf2(PASSWORD),
            "name": u["name"] or "Usuario",
            "paternal_surname": u["paternal_surname"] or "Eliminado",
            "maternal_surname": u["maternal_surname"],
            "profile_picture": image(u["profile_picture"]),
            "state": "deleted" if u["state"] == "deleted" else "active",
        })

    condos = rows("select c.*, v.ecrpc_document, v.aana_document, v.condominium_rfc_document, v.owner_ine_document"
                  " from condominiums c left join temporary_condominium_verification_data v using (condominium_id)"
                  " where c.digital_state = 'approved' order by c.short_code")
    approved = {c["condominium_id"] for c in condos}
    for c in condos:
        insert("condominiums", {
            "condominium_id": local_id(c["condominium_id"]),
            "short_code": codes[str(c["short_code"])],
            "admin_id": ids[c["user_id"]],
            "name": c["name"],
            "street": c["street"],
            "neighborhood": c["neighborhood"],
            "postal_code": c["postal_code"].strip(),
            "municipality": c["municipality"],
            "city": c["city"],
            "state": c["state"],
            "deed": c["ecrpc_document"] or "",
            "minutes": c["aana_document"] or "",
            "tax_id": c["condominium_rfc_document"] or "",
            "identification": c["owner_ine_document"] or "",
        })

    for u in rows("select * from condominium_units order by condominium_id, name"):
        if u["condominium_id"] in approved:
            insert("condominium_units", {"condominium_unit_id": local_id(u["condominium_unit_id"]),
                                         "condominium_id": ids[u["condominium_id"]], "name": u["name"]})

    denied = {(o["user_id"], o["condominium_id"]) for o in rows(
        "select o.user_id, o.condominium_id from permission_overrides o join permissions p using (permission_id)"
        f" where not o.allowed and p.name = '{CREATE_LOANS_PERMISSION}'")}
    for m in rows("select * from condominium_members"):
        if m["condominium_id"] in approved:
            insert("condominium_members", {
                "user_id": ids[m["user_id"]], "condominium_id": ids[m["condominium_id"]],
                "condominium_unit_id": ids[m["condominium_unit_id"]],
                "can_request_loans": (m["user_id"], m["condominium_id"]) not in denied})

    for p in rows("select * from pending_condominium_members"):
        if p["condominium_id"] in approved:
            insert("pending_condominium_members", {
                "user_id": ids[p["user_id"]], "condominium_id": ids[p["condominium_id"]], "unit": p["unit"],
                "suggested_unit_id": ids.get(p["suggested_unit_id"])})

    articles = rows("select a.*, (select min(c.name) from article_categories ac join categories c using (category_id)"
                    " where ac.article_id = a.article_id) as category from articles a order by a.article_id")
    for a in articles:
        if a["condominium_id"] not in approved:
            continue
        offered = sorted({nearest_duration(d) for d in a["loan_durations"]})
        insert("articles", {
            "article_id": local_id(a["article_id"]),
            "condominium_id": ids[a["condominium_id"]],
            "lending_user": ids[a["lending_user"]],
            "name": a["name"] or "Artículo",
            "category": CATEGORIES.index(a["category"]) if a["category"] in CATEGORIES else len(CATEGORIES) - 1,
            "description": a["description"],
            "physical_condition": CONDITIONS.index(a["state"]),
            "image": image(a["image"]),
            "loan_durations": ",".join(map(str, offered)),
            "availability": a["availability"].upper(),
            "deleted": a["deleted_at"] is not None,
        })

    loans = {}
    for l in rows("select * from loans order by confirmation_time nulls last, loan_id"):
        if l["article_id"] not in ids:
            continue
        loans[l["loan_id"]] = l
        insert("loans", {
            "loan_id": local_id(l["loan_id"]),
            "article_id": ids[l["article_id"]],
            "lender_id": ids[l["lender_id"]],
            "user_id": ids[l["user_id"]],
            "request_text": l["request_text"],
            "days": l["days"],
            "state": "FINISHED" if l["state"] == "returned" else l["state"].upper(),
            "code": l["confirmation_code"],
            "start_time": date(l["confirmation_time"]),
            "return_time": date(l["return_time"]),
        })

    for r in rows("select * from reviews order by review_id"):
        if r["loan_id"] in loans:
            insert("reviews", {
                "review_id": local_id(r["review_id"]), "loan_id": ids[r["loan_id"]],
                "author_id": ids[r["reviewer_id"]], "user_id": ids[r["reviewed_id"]],
                "review_text": r["review_text"], "rating": r["rating"] * RATING_SCALE})

    for r in rows("select * from reports order by report_id"):
        loan = loans.get(r["loan_id"])
        if loan is None:
            continue
        reported = loan["user_id"] if r["author_id"] == loan["lender_id"] else loan["lender_id"]
        insert("reports", {
            "report_id": local_id(r["report_id"]), "loan_id": ids[r["loan_id"]],
            "author_id": ids[r["author_id"]], "user_id": ids[reported],
            "report_text": r["report_text"], "state": r["state"].upper()})

    for e in rows("select * from report_evidences order by report_evidence_id"):
        path = image(e["image"]) or e["image"]
        if e["report_id"] in ids and path:
            insert("report_evidences", {"report_id": ids[e["report_id"]], "image": path})

    for n in rows("select * from notifications order by created_at"):
        insert("notifications", {"user_id": ids[n["user_id"]], "header": n["header"], "body": n["body"],
                                 "is_read": n["read_at"] is not None})

    out.append("UPDATE users SET computed_rating = COALESCE((SELECT CAST(AVG(rating) AS INTEGER)"
               " FROM reviews WHERE reviews.user_id = users.user_id), 0);")

    with open(os.path.join(ASSETS, "seed.sql"), "w", encoding="utf-8") as f:
        f.write("\n".join(out) + "\n")
    print(f"{len(out)} sentencias, {len(os.listdir(IMAGES))} imágenes")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
