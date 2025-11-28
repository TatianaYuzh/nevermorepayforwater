package com.smallangrycoders.nevermorepayforwater;


import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class StCityAdapter  extends RecyclerView.Adapter<StCityAdapter.ViewHolder>{


    interface OnStCityClickListener{
        void onStCityClick(StCity state, int position);
    }

    private OnStCityClickListener onClickListener;
    DateTimeFormatter formatq = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final LayoutInflater inflater;
    private List<StCity> states;
    private final Context context;

    StCityAdapter(Context context, List<StCity> states, OnStCityClickListener onClickListener, Context context1) {
        this.onClickListener = onClickListener;
        this.states = states;
        this.inflater = LayoutInflater.from(context);

        this.context = context1;
    }

    public void SetOnCl(OnStCityClickListener onClickListener){ this.onClickListener = onClickListener;}
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = inflater.inflate(R.layout.list_item, parent, false);
        return new ViewHolder(view);
    }
    public void setArrayMyData(List<StCity> arrayMyData) {
        this.states = arrayMyData;
    }
    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        position = holder.getAdapterPosition();
        StCity state = states.get(position);
        holder.nameView.setText(state.getName());

    // Ensure exactly one space between label and value
    String tempro = this.context.getString(R.string.tempro);
    if (tempro == null) tempro = "Температура:";
    String tempVal = state.getTemp() == null ? "--" : state.getTemp().toString();
    String tempLabel = tempro.trim() + " ";
    holder.tempView.setText(tempLabel + tempVal);

        if (state.getSyncDate()!= null){
            String refreshed = this.context.getString(R.string.refreshed);
            if (refreshed == null) refreshed = "Обновлено";
            String refreshedLabel = refreshed.trim() + " ";
            holder.syncDateView.setText(refreshedLabel + state.getSyncDate().format(formatq));
        } else {
            holder.syncDateView.setText("");
        }

        int finalPosition = position;
        holder.itemView.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v)
            {
                 onClickListener.onStCityClick(state, finalPosition);
                if (state.getSyncDate()!= null){
                    holder.tempView.setText(R.string.refresh_data);
                    holder.syncDateView.setText(R.string.refresh_data);
                }
            }
        });

        // Long press: confirm and delete single city
        holder.itemView.setOnLongClickListener(v -> {
            new android.app.AlertDialog.Builder(context)
                    .setTitle("Удалить город")
                    .setMessage("Удалить город '" + state.getName() + "'?")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        // delete from DB and update adapter list
                        try {
                            DBCities db = new DBCities(context);
                            int deleted = db.deleteCity(state.getId());
                            if (deleted > 0) {
                                states.remove(finalPosition);
                                notifyItemRemoved(finalPosition);
                                android.view.View root = ((android.app.Activity) context).findViewById(android.R.id.content);
                                com.google.android.material.snackbar.Snackbar.make(root, "Город удалён", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();
                            } else {
                                android.widget.Toast.makeText(context, "Не удалось удалить город", android.widget.Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            android.widget.Toast.makeText(context, "Ошибка: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return states.size();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView nameView, tempView, syncDateView;
        ViewHolder(View view){
            super(view);
            nameView = view.findViewById(R.id.name);
            tempView = view.findViewById(R.id.temp);
            syncDateView = view.findViewById(R.id.syncDate);
        }
    }
}
