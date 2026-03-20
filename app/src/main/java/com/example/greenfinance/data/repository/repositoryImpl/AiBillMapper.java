package com.example.greenfinance.data.repository.repositoryImpl;

import android.util.Log;
import com.example.greenfinance.data.model.Bill;
import com.example.greenfinance.data.remote.api.ApiClient;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AI 账单映射类
 */
public class AiBillMapper {
    private static final String TAG = "AiBillMapper";
    private static final Gson gson = ApiClient.getGson();

    private AiBillMapper() {
    }

    static List<Bill> extractBills(Object data) {
        List<Bill> bills = new ArrayList<>();
        try {
            JsonElement element = gson.toJsonTree(data);
            if (element == null || element.isJsonNull()) {
                return bills;
            }
            if (element.isJsonArray()) {
                Type listType = new TypeToken<List<Bill>>() {}.getType();
                return gson.fromJson(element, listType);
            }
            if (element.isJsonObject()) {
                JsonObject obj = element.getAsJsonObject();
                if (obj.has("records") && obj.get("records").isJsonArray()) {
                    Type listType = new TypeToken<List<Bill>>() {}.getType();
                    return gson.fromJson(obj.getAsJsonArray("records"), listType);
                }
                if (obj.has("bill") && obj.get("bill").isJsonObject()) {
                    bills.add(gson.fromJson(obj.getAsJsonObject("bill"), Bill.class));
                    return bills;
                }
                bills.add(gson.fromJson(obj, Bill.class));
                return bills;
            }
        } catch (Exception e) {
            Log.e(TAG, "extractBills error: " + e.getMessage(), e);
        }
        return bills;
    }

    static Bill extractFirstBill(Object data) {
        try {
            JsonElement element = gson.toJsonTree(data);
            if (element == null || element.isJsonNull()) {
                return null;
            }
            if (element.isJsonArray()) {
                if (element.getAsJsonArray().size() == 0) {
                    return null;
                }
                return gson.fromJson(element.getAsJsonArray().get(0), Bill.class);
            }
            if (element.isJsonObject()) {
                JsonObject obj = element.getAsJsonObject();
                if (obj.has("records") && obj.get("records").isJsonArray() && obj.getAsJsonArray("records").size() > 0) {
                    return gson.fromJson(obj.getAsJsonArray("records").get(0), Bill.class);
                }
                if (obj.has("bill") && obj.get("bill").isJsonObject()) {
                    return gson.fromJson(obj.getAsJsonObject("bill"), Bill.class);
                }
                return gson.fromJson(obj, Bill.class);
            }
            return null;
        } catch (Exception e) {
            Log.e(TAG, "extractFirstBill error: " + e.getMessage(), e);
            return null;
        }
    }
}

