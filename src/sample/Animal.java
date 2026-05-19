package sample;

public class Animal {
	
	private String category;
	private String habitat;
	private String diet;
	private String reproduction;

	// Constructor with all 4 parameters
	public Animal(String category, String habitat, String diet, String reproduction) {
		this.category = category;
		this.habitat = habitat;
		this.diet = diet;
		this.reproduction = reproduction;
	}

	// Overloaded constructor with 2 parameters
	public Animal(String category, String habitat) {
		this.category = category;
		this.habitat = habitat;
		this.diet = "";
		this.reproduction = "";
	}

	// Method to fill in missing parameters
	public void completeInfo(String diet, String reproduction) {
		this.diet = diet;
		this.reproduction = reproduction;
	}

	@Override
	public String toString() {
		return "Animal Details:\n" +
				"Category: " + category + "\n" +
				"Habitat: " + habitat + "\n" +
				"Diet: " + diet + "\n" +
				"Reproduction: " + reproduction;
	}
}