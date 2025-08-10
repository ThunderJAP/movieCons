package com.example.moviecorn.services.DBService.entities;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "movies")
public class Movies implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String movieId;
    public String title;
    public String genre;
    public String duration;
    public  String description;
    public String ticketPrice;

    // Default constructor required by Firebase/Room
    public Movies() {}

    public Movies(String movieId,String title, String genre, String duration,String description,String ticketPrice) {
        this.movieId=movieId;
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.description=description;
        this.ticketPrice=ticketPrice;
    }

    // Parcelable implementation
    protected Movies(Parcel in) {
        id=in.readInt();
        movieId = in.readString();
        title = in.readString();
        genre = in.readString();
        duration = in.readString();
        description = in.readString();
        ticketPrice=in.readString();
    }

    public static final Creator<Movies> CREATOR = new Creator<Movies>() {
        @Override
        public Movies createFromParcel(Parcel in) {
            return new Movies(in);
        }

        @Override
        public Movies[] newArray(int size) {
            return new Movies[size];
        }
    };

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeInt(id);
        parcel.writeString(movieId);
        parcel.writeString(title);
        parcel.writeString(genre);
        parcel.writeString(duration);
        parcel.writeString(description);
        parcel.writeString(ticketPrice);
    }

    @Override
    public int describeContents() {
        return 0;
    }
}
