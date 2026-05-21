package shelftrack.model;

import java.util.Objects;

public class StockOperation {

    private Integer id;
    private int productId;
    private int changeValue;
    private String reason;
    private String operationDate;
    private String productName;

    public StockOperation() {
    }

    public StockOperation(Integer id, int productId, int changeValue, String reason, String operationDate) {
        this(id, productId, changeValue, reason, operationDate, null);
    }

    public StockOperation(
            Integer id,
            int productId,
            int changeValue,
            String reason,
            String operationDate,
            String productName
    ) {
        this.id = id;
        this.productId = productId;
        this.changeValue = changeValue;
        this.reason = reason;
        this.operationDate = operationDate;
        this.productName = productName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getChangeValue() {
        return changeValue;
    }

    public void setChangeValue(int changeValue) {
        this.changeValue = changeValue;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getOperationDate() {
        return operationDate;
    }

    public void setOperationDate(String operationDate) {
        this.operationDate = operationDate;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StockOperation that)) {
            return false;
        }
        return productId == that.productId
                && changeValue == that.changeValue
                && Objects.equals(id, that.id)
                && Objects.equals(reason, that.reason)
                && Objects.equals(operationDate, that.operationDate)
                && Objects.equals(productName, that.productName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, changeValue, reason, operationDate, productName);
    }
}
