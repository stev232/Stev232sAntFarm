package io.github.stev232sAntFarmSimulator;

public class Ant {
	private int bronze;
	private int silver;
	private int gold;
	private int diamond;
	private int x;
	private int y;
	public int getBronze() {
		return this.bronze;
	}
	public void setBronze(int bronze) {
		this.bronze = bronze;
	}
	public int getSilver() {
		return this.silver;
	}
	public void setSilver(int silver) {
		this.silver = silver;
	}
	public int getGold() {
		return this.gold;
	}
	public void setGold(int gold) {
	    this.gold = gold;
	}
	public int getDiamond() {
    	return this.diamond;
	}
	public void setDiamond(int diamond) {
		this.diamond = diamond;
	}
		public int getX() {
		return this.x;
	}
	public void setX(int x) {
		this.x = x;
	}
		public int getY() {
		return this.y;
	}
		public void setY(int y) {
		this.y = y;
	}
	public Ant(int x, int y) {
		setBronze(0);
		setSilver(0);
		setGold(0);
		setDiamond(0);
		setX(x);
		setY(y);
	}
	public void incrementBronze() {
		this.bronze++;
	}
	public void incrementSilver() {
		this.silver++;
	}
	public void incrementGold() {
		this.gold++;
	}
	public void incrementDiamond() {
		this.diamond++;
	}
	public void xIncrement() {
	this.x++;
	}
    public void xDecrement() {
    	this.x--;
    }
	public void yIncrement() {
		this.y++;
	}
	public void yDecrement() {
		this.y--;
	}
}