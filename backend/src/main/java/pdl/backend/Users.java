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

	public void setOur_Comments(String commentaire){
		this.our_comments.add(commentaire);
	}

	public void setImages(List<Image> images){
		this.images = images;
	}

	public void setImagesLikes(List<Image> likes_img){
		this.images_like = likes_img;
	}

	public void AddImagesLikes(Image like_img){
		this.images_like.add(like_img);
	}

	public void DeleteOur_Images(Image our_img){
		this.getOurImages().removeIf(img -> img.getId() == our_img.getId());
	}

	public void DeleteImagesLikes(Image likes_img){
		this.getImagesLikes().removeIf(img -> img.getId() == likes_img.getId());
	}

}
