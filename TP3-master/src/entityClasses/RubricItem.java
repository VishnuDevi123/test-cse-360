package entityClasses;

public class RubricItem {

	private int id;
	private String description;
	private int maxScore;
	private double weight;

	// creates an empty rubric item
	public RubricItem() {
		this.id = 0;
		this.description = "";
		this.maxScore = 0;
		this.weight = 0.0;
	}

	// creates a rubric item with explicit id
	public RubricItem(int id, String description, int maxScore, double weight) {
		this.id = id;
		this.description = description;
		this.maxScore = maxScore;
		this.weight = weight;
	}

	// creates a rubric item without specifying id
	public RubricItem(String description, int maxScore, double weight) {
		this.id = 0;
		this.description = description;
		this.maxScore = maxScore;
		this.weight = weight;
	}

	// returns the id value
	public int getId() {
		return id;
	}

	// returns the description value
	public String getDescription() {
		return description;
	}

	// returns the max score value
	public int getMaxScore() {
		return maxScore;
	}

	// returns the weight value
	public double getWeight() {
		return weight;
	}

	// sets the id value
	public void setId(int id) {
		this.id = id;
	}

	// sets the description value
	public void setDescription(String description) {
		this.description = description;
	}

	// sets the max score value
	public void setMaxScore(int maxScore) {
		this.maxScore = maxScore;
	}

	// sets the weight value
	public void setWeight(double weight) {
		this.weight = weight;
	}

	// returns a readable string for debugging
	@Override
	public String toString() {
		return "RubricItem [id=" + id + ", description=" + description + ", maxScore=" + maxScore + ", weight=" + weight
				+ "]";
	}
}

