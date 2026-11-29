package com.startupidea.yipshare.control;

import com.startupidea.yipshare.R;
import com.startupidea.yipshare.components.LoadingOverlay;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import com.startupidea.yipshare.util.ConfirmDialogUtil;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.RecyclerView;

import androidx.appcompat.app.AlertDialog;

import com.startupidea.yipshare.adapters.InboxAdapter;
import com.startupidea.yipshare.adapters.JoinRequestAdapter;
import com.startupidea.yipshare.adapters.NotificacionAdapter;
import com.startupidea.yipshare.database.repository.CondominiumDAO;
import com.startupidea.yipshare.service.condominium.CondominiumService;
import com.startupidea.yipshare.dto.condominium.JoinRequest;
import com.startupidea.yipshare.dto.condominium.Unit;
import com.startupidea.yipshare.util.exception.AppException;
import com.startupidea.yipshare.database.repository.LoanDAO;
import com.startupidea.yipshare.dto.loan.LoanRequest;
import com.startupidea.yipshare.service.loan.LoanService;
import com.startupidea.yipshare.database.repository.NotificationDAO;
import com.startupidea.yipshare.dto.notification.Notification;
import com.startupidea.yipshare.service.notification.NotificationService;
import com.startupidea.yipshare.database.repository.SessionRepository;
import com.startupidea.yipshare.dto.user.User;
import com.startupidea.yipshare.util.TaskUtil;

import java.util.List;

public class NotificacionActivity extends AppCompatActivity {

    private LoanService loanService;
    private CondominiumService condominiumService;
    private NotificationService notificationService;
    private String userId;
    private String condominiumId;
    private final JoinRequestAdapter joinRequestAdapter = joinAdapter();
    private final NotificacionAdapter loanRequestAdapter = loanRequestAdapter();
    private final InboxAdapter inboxAdapter = inboxAdapter();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notificacion);

        Guideline guidelineHeader = findViewById(R.id.guideline_header);
        Guideline guidelineStatus = findViewById(R.id.guideline_status);
        View bottomNav = findViewById(R.id.bottom_nav);
        int headerBase = (int) (48 * getResources().getDisplayMetrics().density);
        int navBase = (int) (64 * getResources().getDisplayMetrics().density);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            guidelineStatus.setGuidelineBegin(bars.top);
            guidelineHeader.setGuidelineBegin(headerBase + bars.top);

            bottomNav.setPadding(0, 0, 0, bars.bottom);
            ViewGroup.LayoutParams lp = bottomNav.getLayoutParams();
            lp.height = navBase + bars.bottom;
            bottomNav.setLayoutParams(lp);

            return insets;
        });



        findViewById(R.id.btn_regresar).setOnClickListener(v -> finish());
        findViewById(R.id.btn_regresar).setOnClickListener(v -> finish());
        findViewById(R.id.nav_inicio).setOnClickListener(v ->
                startActivity(new Intent(NotificacionActivity.this, PantallaPrincipalActivity.class)));

        findViewById(R.id.nav_reportes).setOnClickListener(v ->
                startActivity(new Intent(NotificacionActivity.this, ReporteActivity.class)));

        findViewById(R.id.nav_perfil).setOnClickListener(v ->
                startActivity(new Intent(NotificacionActivity.this, PerfilActivity.class)));
        findViewById(R.id.nav_prestamos).setOnClickListener(v -> {
            startActivity(new Intent(NotificacionActivity.this, PrestamoActivity.class));

        });
        findViewById(R.id.nav_agregar).setOnClickListener(v ->
                startActivity(new Intent(NotificacionActivity.this, FormularioArticuloActivity.class)));

        loanService = new LoanService(new LoanDAO(this));
        condominiumService = new CondominiumService(new CondominiumDAO(this));
        notificationService = new NotificationService(new NotificationDAO(this));
        SessionRepository session = new SessionRepository(this);
        userId = session.getUserId();
        condominiumId = session.getCondominiumId();
        ((RecyclerView) findViewById(R.id.rv_notificaciones))
                .setAdapter(new ConcatAdapter(joinRequestAdapter, loanRequestAdapter, inboxAdapter));
        showLoanRequests();
    }

    private void showLoanRequests() {
        TaskUtil.run(this, () -> new Inbox(
                        loanService.getAllLoanRequests(userId, condominiumId),
                        condominiumService.getAllJoinRequests(userId, condominiumId),
                        notificationService.getAllNotifications()),
                this::showInbox, this::showError);
    }

    private void showInbox(Inbox inbox) {
        List<LoanRequest> requests = inbox.loanRequests;
        List<JoinRequest> joinRequests = inbox.joinRequests;
        boolean notificationsExist = !requests.isEmpty() || !joinRequests.isEmpty() || !inbox.notifications.isEmpty();
        findViewById(R.id.tv_sin_notificaciones).setVisibility(notificationsExist ? View.GONE : View.VISIBLE);
        RecyclerView notificationList = findViewById(R.id.rv_notificaciones);
        notificationList.setVisibility(notificationsExist ? View.VISIBLE : View.GONE);
        joinRequestAdapter.submitList(joinRequests);
        loanRequestAdapter.submitList(requests);
        inboxAdapter.submitList(inbox.notifications);
    }

    private NotificacionAdapter loanRequestAdapter() {
        return new NotificacionAdapter(new NotificacionAdapter.OnLoanRequestAction() {
            @Override
            public void onAccept(LoanRequest request) {
                confirm(getString(R.string.confirmar_aceptar_solicitud, request.getRequesterUsername(), request.getItemName()),
                        () -> loanService.acceptLoanRequest(userId, request.getLoanId()), R.string.solicitud_aceptada);
            }

            @Override
            public void onReject(LoanRequest request) {
                confirm(getString(R.string.confirmar_denegar_solicitud, request.getRequesterUsername(), request.getItemName()),
                        () -> loanService.rejectLoanRequest(userId, request.getLoanId()), R.string.solicitud_denegada);
            }

            @Override
            public void onRequesterClick(LoanRequest request) {
                startActivity(UserFeedbackActivity.intentFor(NotificacionActivity.this, new User(request.getRequesterId(), request.getRequesterUsername())));
            }
        });
    }

    private InboxAdapter inboxAdapter() {
        return new InboxAdapter(new InboxAdapter.OnNotificationAction() {
            @Override
            public void onRead(Notification notification) {
                TaskUtil.run(NotificacionActivity.this, () -> notificationService.markAsRead(notification),
                        NotificacionActivity.this::showLoanRequests, NotificacionActivity.this::showError);
            }

            @Override
            public void onDelete(Notification notification) {
                confirm(getString(R.string.confirmar_eliminar_aviso, notification.getHeader()),
                        () -> notificationService.deleteNotification(notification), R.string.aviso_eliminado);
            }
        });
    }

    private JoinRequestAdapter joinAdapter() {
        return new JoinRequestAdapter(new JoinRequestAdapter.OnJoinRequestAction() {
            @Override
            public void onAccept(JoinRequest request) {
                if (request.getSuggestedUnitId() != null) {
                    confirm(getString(R.string.confirmar_aceptar_union, request.getUsername(), request.getCondominiumName()),
                            () -> condominiumService.acceptJoinRequest(userId, request, null), R.string.union_aceptada);
                    return;
                }
                TaskUtil.run(NotificacionActivity.this, () -> condominiumService.getAllUnits(request.getCondominiumId()),
                        units -> pickUnit(request, units), NotificacionActivity.this::showError);
            }

            @Override
            public void onReject(JoinRequest request) {
                confirm(getString(R.string.confirmar_denegar_union, request.getUsername(), request.getCondominiumName()),
                        () -> condominiumService.rejectJoinRequest(userId, request.getUserId(), request.getCondominiumId()),
                        R.string.union_denegada);
            }

            @Override
            public void onRequesterClick(JoinRequest request) {
                startActivity(UserFeedbackActivity.intentFor(NotificacionActivity.this, new User(request.getUserId(), request.getUsername())));
            }
        });
    }

    private void pickUnit(JoinRequest request, List<Unit> units) {
        if (units.isEmpty()) {
            Toast.makeText(this, R.string.sin_unidades, Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.elegir_unidad, request.getUsername(), request.getUnit()))
                .setItems(units.stream().map(Unit::getName).toArray(String[]::new), (dialog, which) ->
                        answer(() -> condominiumService.acceptJoinRequest(userId, request, units.get(which).getId()),
                                R.string.union_aceptada))
                .setNegativeButton(R.string.opcion_cancelar, null)
                .show();
    }

    private void confirm(String message, Runnable work, int doneMessage) {
        ConfirmDialogUtil.show(this, message, () -> answer(work, doneMessage));
    }

    private void answer(Runnable work, int doneMessage) {
        new LoadingOverlay(this).run(work, () -> {
            Toast.makeText(this, doneMessage, Toast.LENGTH_SHORT).show();
            showLoanRequests();
        }, e -> {
            showError(e);
            showLoanRequests();
        });
    }

    private void showError(AppException e) {
        Toast.makeText(this, e.getMessageRes(), Toast.LENGTH_SHORT).show();
    }

    private static final class Inbox {
        final List<LoanRequest> loanRequests;
        final List<JoinRequest> joinRequests;
        final List<Notification> notifications;

        Inbox(List<LoanRequest> loanRequests, List<JoinRequest> joinRequests, List<Notification> notifications) {
            this.loanRequests = loanRequests;
            this.joinRequests = joinRequests;
            this.notifications = notifications;
        }
    }
}