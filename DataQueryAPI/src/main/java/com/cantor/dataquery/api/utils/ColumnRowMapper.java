package com.cantor.dataquery.api.utils;

import java.lang.reflect.Field;

import javax.persistence.Column;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.BeanPropertyRowMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ColumnRowMapper<T> extends BeanPropertyRowMapper<T> {

	public ColumnRowMapper(final Class<T> mappedClass) {
		super(mappedClass);
	}

	public ColumnRowMapper(Class<T> mappedClass, boolean checkFullyPopulated) {
		super(mappedClass, checkFullyPopulated);
	}

	@Override
	protected String underscoreName(final String name) {
		final Column column;
		final String columnName;
		Field declaredField = null;

		try {
			declaredField = getMappedClass().getDeclaredField(name);
		} catch (NoSuchFieldException | SecurityException e) {
			log.warn("SQL Field {} not found in {}.", name, getMappedClass());
		}

		if (declaredField == null || (column = declaredField.getAnnotation(Column.class)) == null
				|| StringUtils.isEmpty(columnName = column.name())) {
			return super.underscoreName(name);
		}
		
		return StringUtils.lowerCase(columnName);
	}

	public static <T> BeanPropertyRowMapper<T> newInstance(final Class<T> mappedClass) {
		return new ColumnRowMapper<>(mappedClass);
	}
}