package com.example.manga.model;
import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "category")
public class Category {

        @PrimaryKey(autoGenerate = true)
        public int id;

        public String apiId;
        @ColumnInfo(name = "name")
        @NonNull
        public String name;

        public Category(){}

        public Category(String apiId, String name){
                this.apiId = apiId;
                this.name = name;
        }

        public int getId(){
                return id;
        }

        public String getName(){
                return name;
        }

        public String getApiId(){
                return apiId;
        }

        public void setName(String name){
                this.name = name;
        }

        public void setApiId(String apiId){
                this.apiId = apiId;
        }
}