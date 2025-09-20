package com.track.kwick_tracking_app;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class QRCodeAdapter extends RecyclerView.Adapter<QRCodeAdapter.ViewHolder> {
    private Context context;
    private List<String> qrCodeList;

    public QRCodeAdapter(Context context, List<String> qrCodeList) {
        this.context = context;
        this.qrCodeList = qrCodeList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_qr_code, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String qrCode = qrCodeList.get(position);
        holder.qrCodeText.setText(qrCode);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, QRCodeDetailsActivity.class);
            intent.putExtra("qrCode", qrCode);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return qrCodeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView qrCodeText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            qrCodeText = itemView.findViewById(R.id.qrCodeText);
        }
    }
}
