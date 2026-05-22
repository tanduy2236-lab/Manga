package com.example.manga.model;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
@Entity(
        tableName = "page",
        foreignKeys = @ForeignKey(
                entity = Chapter.class,
                parentColumns = "id",
                childColumns = "chapterId",
                onDelete = ForeignKey.CASCADE
        )
)

public class Page {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int chapterId;

    public int pageNumber;

    public String imageUrl;
    @ColumnInfo(name = "localPath")
    private String localPath;

    public boolean isDownloaded;
    public Page(){}

    public Page(

            int chapterId,
            int pageNumber,
            String localPath,
            String imageUrl
    ){


        this.chapterId=chapterId;

        this.pageNumber=pageNumber;

        this.imageUrl=imageUrl;

        this.localPath = localPath;

        this.isDownloaded = true;

    }
    public boolean isDownloaded() {
        return isDownloaded;
    }

    public void setDownloaded(boolean downloaded) {
        isDownloaded = downloaded;
    }
    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }
    public String getLocalPath() {
        return localPath;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }


    public int getChapterId(){
        return chapterId;
    }
    public void setChapterId(int chapterId) { this.chapterId = chapterId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getPageNumber() { return pageNumber; }
    public void setPageNumber(int pageNumber) { this.pageNumber = pageNumber; }


}