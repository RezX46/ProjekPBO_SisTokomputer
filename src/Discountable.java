// interface diskon untuk voucher promo
public interface Discountable {
    double getDiscountPercent();

    void setDiscountPercent(double discountPercent);

    double calculateDiscount(double subtotal);
}
