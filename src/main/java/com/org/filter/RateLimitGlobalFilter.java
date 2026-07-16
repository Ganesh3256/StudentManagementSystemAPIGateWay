package com.org.filter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class RateLimitGlobalFilter implements GlobalFilter, Ordered {

	// Maximum Requests
	private static final int MAX_REQUESTS = 5;

	// Time Window (1 Minute)
	private static final long TIME_WINDOW = 60 * 1000;

	// Store Request Count
	private final Map<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();

	// Store First Request Time
	private final Map<String, Long> requestTime = new ConcurrentHashMap<>();

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

		String clientIp = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();

		long currentTime = System.currentTimeMillis();

		requestTime.putIfAbsent(clientIp, currentTime);

		if (currentTime - requestTime.get(clientIp) > TIME_WINDOW) {

			requestTime.put(clientIp, currentTime);

			requestCounts.put(clientIp, new AtomicInteger(0));
		}

		requestCounts.putIfAbsent(clientIp, new AtomicInteger(0));

		int currentCount = requestCounts.get(clientIp).incrementAndGet();

		if (currentCount > MAX_REQUESTS) {

			exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);

			return exchange.getResponse().setComplete();
		}

		return chain.filter(exchange);
	}

	@Override
	public int getOrder() {

		return -1;
	}
}