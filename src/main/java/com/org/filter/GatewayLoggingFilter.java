package com.org.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class GatewayLoggingFilter implements GlobalFilter, Ordered {

	private static final Logger logger = LoggerFactory.getLogger(GatewayLoggingFilter.class);

	@Override
	public Mono<Void> filter(org.springframework.web.server.ServerWebExchange exchange,
			org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {

		logger.info("========================================");
		logger.info("Request reached API Gateway");
		logger.info("HTTP Method : {}", exchange.getRequest().getMethod());
		logger.info("URL         : {}", exchange.getRequest().getURI());
		logger.info("========================================");

		return chain.filter(exchange).then(Mono.fromRunnable(() -> {

			logger.info("========================================");
			logger.info("Response sent from API Gateway");
			logger.info("Status : {}", exchange.getResponse().getStatusCode());
			logger.info("========================================");

		}));
	}

	@Override
	public int getOrder() {
		return -1;
	}
}