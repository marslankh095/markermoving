package com.track.kwick_tracking_app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
public class CompanyAdapterNew extends RecyclerView.Adapter<CompanyAdapterNew.ViewHolder> {
    private Context context;
    private ArrayList<Company> companyList;

    public CompanyAdapterNew(Context context, ArrayList<Company> companyList) {
        this.context = context;
        this.companyList = companyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row_transporter, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Company company = companyList.get(position);
        holder.companyName.setText(company.getBusinessName());
        holder.businessAddress.setText("Address: " + company.getBusinessAddress());
        holder.companyPhone.setText("Phone: " + company.getPhoneNo());
        holder.companyType.setText("Type: " + company.getType());
        holder.companyEmail.setText("Email: " + company.getEmail());

        // Set a default image (you can replace this with dynamic image loading if needed)
        //holder.truckImage.setImageResource(R.drawable.ic_truck);
    }

    @Override
    public int getItemCount() {
        return companyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView companyName, businessAddress, companyPhone, companyType, companyEmail;
        ImageView truckImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            truckImage = itemView.findViewById(R.id.truckImage);
            companyName = itemView.findViewById(R.id.companyName);
            businessAddress = itemView.findViewById(R.id.business_address);
            companyPhone = itemView.findViewById(R.id.companyPhone);
            companyType = itemView.findViewById(R.id.type);
            companyEmail = itemView.findViewById(R.id.companyEmail);
        }
    }
}
