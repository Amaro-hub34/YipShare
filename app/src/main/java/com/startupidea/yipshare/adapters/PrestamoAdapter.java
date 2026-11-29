package com.startupidea.yipshare.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.startupidea.yipshare.control.DetalleArticuloActivity;
import com.startupidea.yipshare.R;
import com.startupidea.yipshare.dto.loan.Loan;
import com.startupidea.yipshare.dto.loan.LoanStatus;
import com.startupidea.yipshare.util.ImagePreviewUtil;
import com.startupidea.yipshare.util.PhoneUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PrestamoAdapter extends ListAdapter<Loan, PrestamoAdapter.PrestamoViewHolder> {

    private static final String DATE_FORMAT = "dd/MM/yyyy";
    private static final int CARD_IMAGE_MAX_SIZE_PX = 400;

    public PrestamoAdapter() {
        super(new RecordDiff<>(Loan::getId));
    }

    @NonNull
    @Override
    public PrestamoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_prestamo, parent, false);
        return new PrestamoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PrestamoViewHolder holder, int position) {
        Loan loan = getItem(position);
        holder.typeLabel.setText(loan.isLentByMe() ? R.string.prestaste_a : R.string.te_prestaron);
        ImagePreviewUtil.loadInto(holder.itemImage, loan.getImageUri(), CARD_IMAGE_MAX_SIZE_PX);
        holder.itemLabel.setText(loan.getItemName());
        holder.personLabel.setText(loan.getOtherUsername());
        holder.statusLabel.setText(loan.getStatus().getMessageRes());
        holder.statusLabel.setBackgroundResource(loan.getStatus().getBadgeRes());
        String message = whatsAppMessage(holder.itemView.getContext(), loan);
        if (message != null) PhoneUtil.attachWhatsApp(holder.phoneLabel, loan.getOtherPhoneNumber(), message, loan.getImageUri());
        else PhoneUtil.attach(holder.phoneLabel, loan.getOtherPhoneNumber());

        holder.itemView.setOnClickListener(v -> {
            int current = holder.getBindingAdapterPosition();
            if (current == RecyclerView.NO_POSITION) return;

            Context context = v.getContext();
            Intent intent = new Intent(context, DetalleArticuloActivity.class);
            getItem(current).putInto(intent);
            context.startActivity(intent);
        });
    }

    private static String whatsAppMessage(Context context, Loan loan) {
        if (!loan.isLentByMe() && loan.getStatus() == LoanStatus.ACCEPTED)
            return context.getString(R.string.mensaje_interes_articulo, loan.getItemName());
        if (loan.getStatus() == LoanStatus.ON_LOAN && isToday(loan.getEndDate()))
            return context.getString(R.string.mensaje_dia_entrega);
        return null;
    }

    private static boolean isToday(String date) {
        return new SimpleDateFormat(DATE_FORMAT, Locale.ROOT).format(new Date()).equals(date);
    }

    static class PrestamoViewHolder extends RecyclerView.ViewHolder {
        ImageView itemImage;
        TextView typeLabel, itemLabel, personLabel, statusLabel, phoneLabel;

        PrestamoViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.iv_imagen_prestamo);
            typeLabel = itemView.findViewById(R.id.tv_tipo_prestamo);
            itemLabel = itemView.findViewById(R.id.tv_articulo_prestamo);
            personLabel = itemView.findViewById(R.id.tv_persona_prestamo);
            statusLabel = itemView.findViewById(R.id.tv_estado_prestamo);
            phoneLabel = itemView.findViewById(R.id.tv_telefono_prestamo);
        }
    }
}
