
package com.tomato.live.dispatch;

import org.springframework.stereotype.Component;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class DispatchQueue {

    private final BlockingQueue<Long> orderQueue =
            new LinkedBlockingQueue<>();

    public void addOrder(Long orderId) {
        orderQueue.offer(orderId);
    }

    public Long getNextOrder() throws InterruptedException {
        return orderQueue.take();
    }
    public Long pollOrder() {
        return orderQueue.poll();
    }
}
