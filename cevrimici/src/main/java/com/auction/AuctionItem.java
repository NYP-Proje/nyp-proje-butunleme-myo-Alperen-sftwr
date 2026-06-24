package com.auction;
import java.time.LocalDateTime;

public class AuctionItem {
    private Long id;
    private String title;
    private String description;
    private double currentPrice;
    private String highestBidder;
    private LocalDateTime endTime;

    public AuctionItem() {}

    public AuctionItem(Long id, String title, String description, double currentPrice, String highestBidder, LocalDateTime endTime) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.currentPrice = currentPrice;
        this.highestBidder = highestBidder;
        this.endTime = endTime;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getCurrentPrice() { return currentPrice; }
    public String getHighestBidder() { return highestBidder; }
    public LocalDateTime getEndTime() { return endTime; }

    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }
    public void setHighestBidder(String highestBidder) { this.highestBidder = highestBidder; }
}