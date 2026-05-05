package com.utn.apirestdemo2;

import okhttp3.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.List;

public class ApiClient {
    private static final String BASE_URL = "https://app-m-tbzo.onrender.com/";
    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new Gson();
    private static final MediaType JSON = MediaType.parse("application/json");

    public static List<Restaurant> getRestaurants() throws Exception {
        Request request = new Request.Builder().url(BASE_URL + "api/restaurants").build();
        try (Response response = client.newCall(request).execute()) {
            String json = response.body() != null ? response.body().string() : "[]";
            return gson.fromJson(json, new TypeToken<List<Restaurant>>(){}.getType());
        }
    }

    public static Restaurant getRestaurant(int id) throws Exception {
        Request request = new Request.Builder().url(BASE_URL + "api/restaurants/" + id).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new Exception("Error: " + response.code());
            String json = response.body() != null ? response.body().string() : "{}";
            return gson.fromJson(json, Restaurant.class);
        }
    }


    public static Restaurant createRestaurant(Restaurant restaurant, String token) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "api/restaurants")
                .addHeader("Authorization", "Bearer " + token)
                .post(RequestBody.create(gson.toJson(restaurant), JSON))
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new Exception("Error al crear: " + response.code());
            String json = response.body() != null ? response.body().string() : "{}";
            return gson.fromJson(json, Restaurant.class);
        }
    }

    public static Product createProduct(Product product, String token) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "api/products")
                .addHeader("Authorization", "Bearer " + token)
                .post(RequestBody.create(gson.toJson(product), JSON))
                .build();
        try (Response response = client.newCall(request).execute()) {
            String json = response.body() != null ? response.body().string() : "{}";
            if (!response.isSuccessful()) {
                try {
                    org.json.JSONObject errorObj = new org.json.JSONObject(json);
                    String msg = errorObj.optString("message", "Error HTTP " + response.code());
                    String details = errorObj.optString("error", "");
                    if (!details.isEmpty()) msg += " - " + details;
                    throw new Exception(msg);
                } catch (org.json.JSONException e) {
                    throw new Exception("Error HTTP " + response.code());
                }
            }
            org.json.JSONObject jsonObject = new org.json.JSONObject(json);
            String productJson = jsonObject.getJSONObject("product").toString();
            return gson.fromJson(productJson, Product.class);
        }
    }

    public static List<Product> getRestaurantProducts(int restaurantId) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "api/products/restaurant/" + restaurantId)
                .build();
        try (Response response = client.newCall(request).execute()) {
            String json = response.body() != null ? response.body().string() : "[]";
            if (!response.isSuccessful()) {
                try {
                    org.json.JSONObject errorObj = new org.json.JSONObject(json);
                    throw new Exception(errorObj.optString("message", "Error HTTP " + response.code()));
                } catch (org.json.JSONException e) {
                    throw new Exception("Error HTTP " + response.code());
                }
            }
            return gson.fromJson(json, new com.google.gson.reflect.TypeToken<List<Product>>(){}.getType());
        }
    }

        public static Order createOrder(Order orderRequest, String token) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "api/orders")
                .addHeader("Authorization", "Bearer " + token)
                .post(RequestBody.create(gson.toJson(orderRequest), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String json = response.body() != null ? response.body().string() : "{}";
            if (!response.isSuccessful()) {
                try {
                    org.json.JSONObject errorObj = new org.json.JSONObject(json);
                    String msg = errorObj.optString("message", "Error HTTP " + response.code());
                    String details = errorObj.optString("error", "");
                    if (!details.isEmpty()) {
                        msg += " - " + details;
                    }
                    throw new Exception(msg);
                } catch (org.json.JSONException e) {
                    throw new Exception("Error HTTP " + response.code() + ". El servidor devolvió HTML o un formato inválido.");
                }
            }

            org.json.JSONObject jsonObject = new org.json.JSONObject(json);
            String orderJson = jsonObject.getJSONObject("order").toString();
            return gson.fromJson(orderJson, Order.class);
        }
    }

    public static List<Order> getMyOrders(String token) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "api/orders/my")
                .addHeader("Authorization", "Bearer " + token)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "{}";
                try {
                    org.json.JSONObject errorObj = new org.json.JSONObject(errorBody);
                    String msg = errorObj.optString("message", "Error HTTP " + response.code() + " al cargar pedidos");
                    String details = errorObj.optString("error", "");
                    if (!details.isEmpty()) {
                        msg += " - " + details;
                    }
                    throw new Exception(msg);
                } catch (Exception e) {
                    throw new Exception("Error HTTP " + response.code() + " al cargar pedidos.");
                }
            }
            String json = response.body() != null ? response.body().string() : "[]";
            try {
                return gson.fromJson(json, new TypeToken<List<Order>>(){}.getType());
            } catch (Exception e) {
                throw new Exception("El servidor no devolvió una lista JSON válida.");
            }
        }
    }
    
    public static Order updateOrderStatus(int id, String newStatus, String token) throws Exception {
        org.json.JSONObject bodyJson = new org.json.JSONObject();
        bodyJson.put("status", newStatus);

        Request request = new Request.Builder()
                .url(BASE_URL + "api/orders/" + id + "/status")
                .addHeader("Authorization", "Bearer " + token)
                .put(RequestBody.create(bodyJson.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String json = response.body() != null ? response.body().string() : "{}";
            if (!response.isSuccessful()) throw new Exception("Error al actualizar: " + response.code());

            org.json.JSONObject jsonObject = new org.json.JSONObject(json);
            String orderJson = jsonObject.getJSONObject("order").toString();
            return gson.fromJson(orderJson, Order.class);
        }
    }
}