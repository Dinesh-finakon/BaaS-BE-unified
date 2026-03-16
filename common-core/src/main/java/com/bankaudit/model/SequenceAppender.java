package com.bankaudit.model;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "sequence_appender")
@IdClass(SequenceAppenderId.class)
public class SequenceAppender implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "legal_entity_code")
    private Integer legalEntityCode;

    @Id
    @Column(name = "sequence_code")
    private String sequenceCode;

    @Column(name = "sequence_value")
    private Long sequenceValue;

    @Column(name = "prefix")
    private String prefix;

    @Column(name = "suffix")
    private String suffix;
}
