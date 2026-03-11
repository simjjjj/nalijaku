package com.nallijaku.backend.dto;

import jakarta.validation.constraints.Size;

/**
 * 계좌 정보 변경 요청 DTO
 */
public class BankInfoUpdateRequest {
    
    @Size(max = 50, message = "은행명은 50자 이하여야 합니다")
    private String bankName;
    
    @Size(max = 50, message = "계좌번호는 50자 이하여야 합니다")
    private String accountNumber;
    
    // 기본 생성자
    public BankInfoUpdateRequest() {}
    
    // 생성자
    public BankInfoUpdateRequest(String bankName, String accountNumber) {
        this.bankName = bankName;
        this.accountNumber = accountNumber;
    }
    
    // Getters and Setters
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
}