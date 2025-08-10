package com.example.moviecorn.views.booking_history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.moviecorn.R;
import com.example.moviecorn.services.DBService.entities.Booking;
import com.example.moviecorn.services.DBService.entities.Movies;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private List<BookingHistoryActivity.BookingDisplay> bookingList;
    private OnBookingCancelListener cancelListener;

    public interface OnBookingCancelListener {
        void onBookingCancel(BookingHistoryActivity.BookingDisplay bookingDisplay);
    }

    public BookingAdapter(List<BookingHistoryActivity.BookingDisplay> bookingList, OnBookingCancelListener listener) {
        this.bookingList = bookingList;
        this.cancelListener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingHistoryActivity.BookingDisplay item = bookingList.get(position);

        holder.textViewTitle.setText(item.movie.title);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        String dateStr = sdf.format(new java.util.Date(item.booking.date));

        holder.textViewDateSeat.setText(dateStr + " - Seat: " + item.booking.seatNumber);

        holder.buttonCancel.setOnClickListener(v -> {
            if (cancelListener != null) {
                cancelListener.onBookingCancel(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {

        TextView textViewTitle, textViewDateSeat;
        Button buttonCancel;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.textViewBookingMovieTitle);
            textViewDateSeat = itemView.findViewById(R.id.textViewBookingDateSeat);
            buttonCancel = itemView.findViewById(R.id.buttonCancelBooking);
        }
    }
}
