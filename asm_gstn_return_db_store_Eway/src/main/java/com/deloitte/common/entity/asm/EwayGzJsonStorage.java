package com.deloitte.common.entity.asm;

import java.sql.Timestamp;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.JsonNode;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "eway_gz_json_storage", schema = "asm")
public class EwayGzJsonStorage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long returnFileDetailPrimaryId;

	private Long returnFileCountPrimarId;

	private String filePath;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "json_data")
	private JsonNode jsonData;

	private Integer fileNumber;

	private Integer sequenceNumber;

	private String dt;

	private String category;

	private Timestamp insertDt;
}