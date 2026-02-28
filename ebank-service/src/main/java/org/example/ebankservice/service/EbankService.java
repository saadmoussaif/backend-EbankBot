package org.example.ebankservice.service;

import org.example.ebankservice.Repostory.BankAccountRepository;
import org.example.ebankservice.entities.BankAccount;
import org.example.ebankservice.feign.CustomerRestClient;
import org.example.ebankservice.modele.Customer;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class EbankService {

    private BankAccountRepository accountRepository;
    private CustomerRestClient    customerRestClient;

    public EbankService(BankAccountRepository bankAccountRepository, CustomerRestClient customerRestClient, CustomerRestClient customerRestClient1) {
        this.accountRepository = bankAccountRepository;
        this.customerRestClient = customerRestClient;
    }
    @McpTool(description = "Get all bank account")
    public List<BankAccount> getallbankaccounts(){
        return accountRepository.findAll();
    }
    @McpTool(description = "Find a bank account by id")
public BankAccount findBankAccountById(@McpToolParam(description = "the bank account id") String id){
    BankAccount bankAccount = accountRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Account not found"));
    bankAccount.setCustomer
            (customerRestClient.getCustomerById(bankAccount.getCustomerId()));
    return bankAccount;
}
@McpTool(description = " save a new bank account")
public BankAccount save(@McpToolParam(description = "bank account to save(balance,CustomerId,type)") BankAccount bankAccount){
        try {
            Customer customer =customerRestClient.getCustomerById(bankAccount.getCustomerId());

            bankAccount.setId(UUID.randomUUID().toString());
            bankAccount.setCreatedAt(new Date());
            return accountRepository.save(bankAccount);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }

}


}
