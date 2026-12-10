public class PrebuiltPC extends Product {
    private String specDescription;
    private String caseInfo;
    private String psuInfo;

    public PrebuiltPC() {
        super();
    }

    public PrebuiltPC(int id, String name, ProductCondition condition,
            double sellingPrice, double costPrice, int stock, int warrantyMonths,
            String specDescription, String caseInfo, String psuInfo) {
        super(id, name, condition, sellingPrice, costPrice, stock, warrantyMonths);
        this.specDescription = specDescription;
        this.caseInfo = caseInfo;
        this.psuInfo = psuInfo;
    }

    @Override
    public String getCategory() {
        return "PC Pre-built";
    }

    @Override
    public String getSpecSummary() {
        return specDescription + " | Casing: " + caseInfo + " | PSU: " + psuInfo;
    }

    public String getSpecDescription() {
        return specDescription;
    }

    public void setSpecDescription(String specDescription) {
        this.specDescription = specDescription;
    }

    public String getCaseInfo() {
        return caseInfo;
    }

    public void setCaseInfo(String caseInfo) {
        this.caseInfo = caseInfo;
    }

    public String getPsuInfo() {
        return psuInfo;
    }

    public void setPsuInfo(String psuInfo) {
        this.psuInfo = psuInfo;
    }
}
