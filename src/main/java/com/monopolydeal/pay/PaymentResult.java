package com.monopolydeal.pay;

public class PaymentResult {
    private boolean success;
    private String message;
    private int playerNewBalance;
    private long transactionId;

    // 无参构造
    public PaymentResult() {}

    // 全参构造
    public PaymentResult(boolean success, String message, int playerNewBalance, long transactionId) {
        this.success = success;
        this.message = message;
        this.playerNewBalance = playerNewBalance;
        this.transactionId = transactionId;
    }

    // Getter 和 Setter（解决 IDE 找不到方法的问题）
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getPlayerNewBalance() {
        return playerNewBalance;
    }

    public void setPlayerNewBalance(int playerNewBalance) {
        this.playerNewBalance = playerNewBalance;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(long transactionId) {
        this.transactionId = transactionId;
    }

    // 静态工厂方法
    public static PaymentResult success(String msg, int newBalance, long tid) {
        return new PaymentResult(true, msg, newBalance, tid);
    }

    public static PaymentResult fail(String msg) {
        return new PaymentResult(false, msg, -1, -1);
    }
}