package com.example.moviecorn.views.booking;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;

import java.util.ArrayList;
import java.util.List;

public class SeatAdapter extends BaseAdapter {
    private Context context;
    private List<String> seats;
    private List<String> bookedSeats;
    private List<String> selectedSeats;

    public SeatAdapter(Context context, List<String> seats, List<String> bookedSeats) {
        this.context = context;
        this.seats = seats;
        this.bookedSeats = bookedSeats;
        this.selectedSeats = new ArrayList<>();
    }

    @Override
    public int getCount() {
        return seats.size();
    }

    @Override
    public Object getItem(int position) {
        return seats.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public List<String> getSelectedSeats() {
        return selectedSeats;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Button btn;
        if (convertView == null) {
            btn = new Button(context);
            btn.setLayoutParams(new ViewGroup.LayoutParams(150, 150));
        } else {
            btn = (Button) convertView;
        }

        String seat = seats.get(position);
        btn.setText(seat);

        if (bookedSeats.contains(seat)) {
            btn.setEnabled(false);
            btn.setBackgroundColor(Color.GRAY);
        } else {
            btn.setEnabled(true);
            btn.setBackgroundColor(selectedSeats.contains(seat) ? Color.GREEN : Color.LTGRAY);

            btn.setOnClickListener(v -> {
                if (selectedSeats.contains(seat)) {
                    selectedSeats.remove(seat);
                } else {
                    selectedSeats.add(seat);
                }
                notifyDataSetChanged();
            });
        }
        return btn;
    }
}
