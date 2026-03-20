package com.example.greenfinance.data.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

import lombok.Data;

public class Category implements Parcelable {
    private long id;
    private String name;
    private String categoryIcon;
    private int type; // 1=支出，2=收入
    private int sortOrder;
    private List<SubCategory> subCategories;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategoryIcon() {
        return categoryIcon;
    }

    public void setCategoryIcon(String categoryIcon) {
        this.categoryIcon = categoryIcon;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public List<SubCategory> getSubCategories() {
        return subCategories;
    }

    public void setSubCategories(List<SubCategory> subCategories) {
        this.subCategories = subCategories;
    }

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

    public static class SubCategory implements Parcelable {
        private long id;
        private long categoryId;
        private String name;
        private String categoryIcon;
        private String keywords;
        private int sortOrder;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCategoryIcon() {
            return categoryIcon;
        }

        public void setCategoryIcon(String categoryIcon) {
            this.categoryIcon = categoryIcon;
        }

        public String getKeywords() {
            return keywords;
        }

        public void setKeywords(String keywords) {
            this.keywords = keywords;
        }

        public int getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(int sortOrder) {
            this.sortOrder = sortOrder;
        }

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
            dest.writeInt(sortOrder);
        }
    }
}