package com.track.kwick_tracking_app;

import android.os.Parcel;
import android.os.Parcelable;
import com.google.firebase.database.PropertyName;
public class Company implements Parcelable {
    @PropertyName("BusinessName")
    private String businessName;

    @PropertyName("BusinessAddress")
    private String businessAddress;

    @PropertyName("Email")
    private String email;

    @PropertyName("PhoneNo")
    private String phoneNo;

    @PropertyName("Type")
    private String type;

    public Company() {
    }
    protected Company(Parcel in) {
        businessName = in.readString();
        businessAddress = in.readString();
        email = in.readString();
        phoneNo = in.readString();
        type = in.readString();
    }

    public static final Creator<Company> CREATOR = new Creator<Company>() {
        @Override
        public Company createFromParcel(Parcel in) {
            return new Company(in);
        }

        @Override
        public Company[] newArray(int size) {
            return new Company[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(businessName);
        dest.writeString(businessAddress);
        dest.writeString(email);
        dest.writeString(phoneNo);
        dest.writeString(type);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public String getBusinessName() {
        return businessName;
    }

    public String getBusinessAddress() {
        return businessAddress;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public String getType() {
        return type;
    }
}
