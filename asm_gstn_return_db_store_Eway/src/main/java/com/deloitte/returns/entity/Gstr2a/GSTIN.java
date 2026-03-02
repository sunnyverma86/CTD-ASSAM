package com.deloitte.returns.entity.Gstr2a;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
@Table(name="gstin",schema = "gstr2a")
public class GSTIN {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String gstin;
    
    @Column
    private String retPeriod;
    
    @Column
    private Boolean foundInfo=true;

    @Column
    private Boolean isProcessed=false;

    @Column(name = "create_date_time", updatable = false)
    private LocalDateTime createDateTime;
    @Column(name = "updated_date_time")
    private LocalDateTime updatedDateTime;


    @PrePersist
    protected void onCreate(){
        createDateTime = LocalDateTime.now();
        updatedDateTime = LocalDateTime.now();
    }
    @PreUpdate
    protected void onUpdate() {
        updatedDateTime = LocalDateTime.now();
    }


}
