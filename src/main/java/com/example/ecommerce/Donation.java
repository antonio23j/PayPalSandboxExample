package com.example.ecommerce;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "donations")
public class Donation {
    @Id
    private String id;
    private String donorName;
    private Double amount;
    private String currency;
    private String status;
    @CreatedDate
    private Date createdAt = new Date();
}
