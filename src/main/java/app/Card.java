package app;

import javafx.scene.image.ImageView;

class Card {
	private String name;
	private ImageView image;
	public Card(String name, ImageView image) {
		this.name = name;
		this.image = image;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public ImageView getImage() {
		return image;
	}
	public void setImage(ImageView image) {
		this.image = image;
	}
	@Override
	public String toString() {
		return "Card [name=" + name + ", image=" + image + "]";
	}

}
