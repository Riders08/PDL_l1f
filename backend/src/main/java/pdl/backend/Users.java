package pdl.backend;

import java.util.ArrayList;
import java.util.List;

public class Users {
	private long id;
	private String username;
	private String password;
	private boolean isAdmin;
	private List<Image> images;
	private List<Image> images_like;
	private ArrayList<String> our_comments;

	public Users(long id, String username, String password, boolean isAdmin) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.isAdmin = isAdmin;
        this.images = new ArrayList<>();
        this.images_like = new ArrayList<>();
		this.our_comments = new ArrayList<>();
    }

	public long getId(){
		return this.id;
	}
	
	public String getUserName(){
		return this.username;
	}

	public String getPassword(){
		return this.password;
	}

	public boolean getRole(){
		return this.isAdmin;
	}

	public List<Image> getOurImages(){
		return this.images;
	}

	public List<Image> getImagesLikes(){
		return this.images_like;
	}

	public ArrayList<String> getOur_Comments(){
		return this.our_comments;
	}

	public void setImages(List<Image> images){
		this.images = images;
	}

	public void setImagesLikes(List<Image> likes_img){
		this.images_like = likes_img;
	}
}
