// pemasok barang ke toko
public class Supplier {
    private int id;
    private String name;
    private String contactInfo;
    private boolean suppliesUsedItems; // true kalau menyuplai barang bekas

    public Supplier() {
        this.contactInfo = "";
    }

    public Supplier(int id, String name, String contactInfo, boolean suppliesUsedItems) {
        this.id = id;
        this.name = name;
        setContactInfo(contactInfo);
        this.suppliesUsedItems = suppliesUsedItems;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = (contactInfo == null) ? "" : contactInfo.trim();
    }

    public boolean isSuppliesUsedItems() {
        return suppliesUsedItems;
    }

    public void setSuppliesUsedItems(boolean suppliesUsedItems) {
        this.suppliesUsedItems = suppliesUsedItems;
    }

    @Override
    public String toString() {
        return name + (suppliesUsedItems ? " (barang bekas)" : "");
    }
}
