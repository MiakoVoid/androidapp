package com.example.greenfinance.data.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

import lombok.Data;

@Data
public class Category implements Parcelable {
    private long id;
    private String name;
    private String categoryIcon;
    private int type; // 1=支出，2=收入
    private int sortOrder;
    private List<SubCategory> subCategories;

    public Category() {
    }

    protected Category(Parcel in) {
        id = in.readLong();
        name = in.readString();
        categoryIcon = in.readString();
        type = in.readInt();
        sortOrder = in.readInt();
        subCategories = in.createTypedArrayList(SubCategory.CREATOR);
    }

    public static final Creator<Category> CREATOR = new Creator<Category>() {
        @Override
        public Category createFromParcel(Parcel in) {
            return new Category(in);
        }

        @Override
        public Category[] newArray(int size) {
            return new Category[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(name);
        dest.writeString(categoryIcon);
        dest.writeInt(type);
        dest.writeInt(sortOrder);
        dest.writeTypedList(subCategories);
    }
@Data
    public static class SubCategory implements Parcelable {
        private long id;
        private long categoryId;
        private String name;
        private String categoryIcon;
        private String keywords;
        private int sortOrder;


        public SubCategory() {
        }

        protected SubCategory(Parcel in) {
            id = in.readLong();
            categoryId = in.readLong();
            name = in.readString();
            categoryIcon = in.readString();
            keywords = in.readString();
            sortOrder = in.readInt();
        }

        public static final Creator<SubCategory> CREATOR = new Creator<SubCategory>() {
            @Override
            public SubCategory createFromParcel(Parcel in) {
                return new SubCategory(in);
            }

            @Override
            public SubCategory[] newArray(int size) {
                return new SubCategory[size];
            }
        };

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeLong(id);
            dest.writeLong(categoryId);
            dest.writeString(name);
            dest.writeString(categoryIcon);
            dest.writeString(keywords);
            dest.writeInt(sortOrder);
        }
    }
}