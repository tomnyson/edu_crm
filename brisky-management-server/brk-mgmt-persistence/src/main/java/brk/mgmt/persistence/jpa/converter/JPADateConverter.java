package brk.mgmt.persistence.jpa.converter;

import brk.mgmt.common.util.DateTimeUtil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.sql.Date;
import java.time.LocalDate;

@Converter
public class JPADateConverter implements
        AttributeConverter<java.util.Date, Date> {
    @Override
    public Date convertToDatabaseColumn(java.util.Date attribute) {
        if (attribute == null) {
            return null;
        }
        LocalDate localDate = DateTimeUtil.toICTLocalDate(attribute);
        return Date.valueOf(localDate);
    }

    @Override
    public java.util.Date convertToEntityAttribute(Date dbDate) {
        if (dbDate == null) {
            return null;
        }
        return DateTimeUtil.fromICTLocalDate(dbDate.toLocalDate());
    }
}
