package com.uninter.ads.back_end.infrastructure.integration;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class MockPagamentoService {

    public boolean processarPagamento(BigDecimal valorTotal) {
        // Regra de negócio do Mock: Se o pedido for muito caro, o cartão "recusa" 
        // Esta regra é somente para testarmos algum tipo erro. Aqui poderiam ser criadas outras regras.
        
        // Se for um valor acima do esperado, recusa.
        if (valorTotal.compareTo(new BigDecimal("1800.00")) > 0) {
            System.out.println("Mock de Pagamento: RECUSADO! Valor é muito alto! (" + valorTotal + ")");
            return false;
        }
        
        System.out.println("Mock de Pagamento: APROVADO! Transação gerada: " + UUID.randomUUID().toString());
        return true;
    }
}
