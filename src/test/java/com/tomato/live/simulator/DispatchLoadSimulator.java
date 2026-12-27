
package com.tomato.live.simulator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DispatchLoadSimulator {

    private static final int TOTAL_RIDERS = 100;
    private static final int TOTAL_ORDERS = 200;

    public static void main(String[] args) {

        Random random = new Random();

        List<Rider> riders = new ArrayList<>();
        List<Order> orders = new ArrayList<>();

        for (int i = 1; i <= TOTAL_RIDERS; i++) {
            riders.add(new Rider(i,
                    12.9716 + random.nextDouble() * 0.05,
                    77.5946 + random.nextDouble() * 0.05));
        }

        for (int i = 1; i <= TOTAL_ORDERS; i++) {
            orders.add(new Order(i,
                    12.9716 + random.nextDouble() * 0.05,
                    77.5946 + random.nextDouble() * 0.05));
        }

        long startTime = System.currentTimeMillis();

        int assignedOrders = 0;

        for (Order order : orders) {

            Rider nearestRider = null;
            double minimumDistance = Double.MAX_VALUE;

            for (Rider rider : riders) {

                double distance = Math.sqrt(
                        Math.pow(order.latitude - rider.latitude, 2)
                                + Math.pow(order.longitude - rider.longitude, 2)
                );

                if (distance < minimumDistance) {
                    minimumDistance = distance;
                    nearestRider = rider;
                }
            }

            if (nearestRider != null) {
                assignedOrders++;
            }
        }

        long endTime = System.currentTimeMillis();

        System.out.println("Total Riders: " + riders.size());
        System.out.println("Total Orders: " + orders.size());
        System.out.println("Orders Matched: " + assignedOrders);
        System.out.println("Processing Time: "
                + (endTime - startTime) + " ms");
    }

    static class Rider {
        int id;
        double latitude;
        double longitude;

        Rider(int id, double latitude, double longitude) {
            this.id = id;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    static class Order {
        int id;
        double latitude;
        double longitude;

        Order(int id, double latitude, double longitude) {
            this.id = id;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }
}
