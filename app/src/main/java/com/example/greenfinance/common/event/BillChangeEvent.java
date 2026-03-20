package com.example.greenfinance.common.event;

import com.example.greenfinance.data.model.Bill;

public final class BillChangeEvent {

    public enum Action {
        UPSERT,
        DELETE
    }

    private final Action action;
    private final long billId;
    private final Bill bill;

    private BillChangeEvent(Action action, long billId, Bill bill) {
        this.action = action;
        this.billId = billId;
        this.bill = bill;
    }

    public static BillChangeEvent upsert(Bill bill) {
        long id = bill != null && bill.getId() != null ? bill.getId() : 0L;
        return new BillChangeEvent(Action.UPSERT, id, bill);
    }

    public static BillChangeEvent delete(long billId) {
        return new BillChangeEvent(Action.DELETE, billId, null);
    }

    public Action getAction() {
        return action;
    }

    public long getBillId() {
        return billId;
    }

    public Bill getBill() {
        return bill;
    }
}

