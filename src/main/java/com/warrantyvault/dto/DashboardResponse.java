
package com.warrantyvault.dto;

public class DashboardResponse {

    private long totalProducts;
    private long activeWarranties;
    private long expiringSoon;
    private long expiredWarranties;

    public DashboardResponse() {
    }

    public DashboardResponse(
            long totalProducts,
            long activeWarranties,
            long expiringSoon,
            long expiredWarranties) {

        this.totalProducts = totalProducts;
        this.activeWarranties = activeWarranties;
        this.expiringSoon = expiringSoon;
        this.expiredWarranties = expiredWarranties;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getActiveWarranties() {
        return activeWarranties;
    }

    public void setActiveWarranties(long activeWarranties) {
        this.activeWarranties = activeWarranties;
    }

    public long getExpiringSoon() {
        return expiringSoon;
    }

    public void setExpiringSoon(long expiringSoon) {
        this.expiringSoon = expiringSoon;
    }

    public long getExpiredWarranties() {
        return expiredWarranties;
    }

    public void setExpiredWarranties(long expiredWarranties) {
        this.expiredWarranties = expiredWarranties;
    }
}
