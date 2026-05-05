package com.utn.apirestdemo2;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(List<Order> orderList, OnOrderClickListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.tvOrderId.setText("Pedido #" + order.id);
        holder.tvOrderAddress.setText(order.delivery_address);
        holder.tvOrderTotal.setText("Total: $" + String.format("%.2f", order.total_amount));

        String status = (order.status != null) ? order.status.toLowerCase() : "pending";
        holder.tvOrderStatus.setText(status.toUpperCase());

        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(20f);
        int color = Color.GRAY;
        if (status.equals("delivered")) color = Color.parseColor("#4CAF50");
        else if (status.equals("pending")) color = Color.parseColor("#FF9800");
        else if (status.equals("preparing")) color = Color.parseColor("#2196F3");

        shape.setColor(color);
        holder.tvOrderStatus.setBackground(shape);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(order);
        });
    }

    @Override
    public int getItemCount() {
        return (orderList != null) ? orderList.size() : 0;
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatus, tvOrderAddress, tvOrderTotal;
        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderAddress = itemView.findViewById(R.id.tvOrderAddress);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
        }
    }
}