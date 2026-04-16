public class CartItem {

    String medName;
    int quantity;
    double pricePerUnit;
    double total;

    public CartItem(String medName, int quantity, double pricePerUnit) {
        this.medName = medName;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.total = quantity * pricePerUnit;
    }
}