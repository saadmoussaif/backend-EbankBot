package org.example.ebankservice.controller;

import org.example.ebankservice.entities.BankAccount;
import org.example.ebankservice.service.EbankService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EbankRestContoller {
    private EbankService ebankService;


    public EbankRestContoller(EbankService ebankService) {
        this.ebankService = ebankService;
    }
    @GetMapping("/accounts")
    public List<BankAccount> getallbankaccounts(){
        return ebankService.getallbankaccounts();
    }
    @GetMapping("/accounts/{id}")
    public BankAccount findBankAccountById(@PathVariable String id){
       return ebankService.findBankAccountById(id);
    }
@PostMapping("/accounts")
    public BankAccount save( @RequestBody BankAccount bankAccount){
         return ebankService.save(bankAccount);
    }


}
