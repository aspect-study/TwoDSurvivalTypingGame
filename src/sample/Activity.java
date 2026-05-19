package sample;

public class Activity {
	public static void main(String[] args) {
		// Creating objects with 4 parameters
		Animal lion = new Animal("Mammal", "Savanna", "Carnivore", "Viviparous");
		Animal eagle = new Animal("Bird", "Mountains", "Carnivore", "Oviparous");
		Animal frog = new Animal("Amphibian", "Wetlands", "Insectivore", "Oviparous");

		// Creating objects with 2 parameters
		Animal snake = new Animal("Reptile", "Desert");
		Animal fish = new Animal("Fish", "Ocean");

		// Filling in missing information for 2-parameter objects
		snake.completeInfo("Carnivore", "Oviparous");
		fish.completeInfo("Herbivore", "Oviparous");

		// Printing all objects
		System.out.println(lion + "\n");
		System.out.println(eagle + "\n");
		System.out.println(frog + "\n");
		System.out.println(snake + "\n");
		System.out.println(fish + "\n");
	}
}
