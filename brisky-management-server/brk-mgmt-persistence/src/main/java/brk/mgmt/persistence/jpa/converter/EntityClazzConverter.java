package brk.mgmt.persistence.jpa.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.log4j.Log4j2;

@Converter
@Log4j2
public class EntityClazzConverter implements
        AttributeConverter<Class<?>, String> {

    @Override
    public String convertToDatabaseColumn(Class<?> entityClazz) {
        if (entityClazz == null) {
            return null;
        }
        return entityClazz.getName();
    }

    @Override
    public Class<?> convertToEntityAttribute(String entityClazzName) {
        if (entityClazzName == null) {
            return null;
        }
        try {
            return Class.forName(entityClazzName);
        } catch (ClassNotFoundException e) {
            log.warn("Cannot find entity clazz with name: {}", entityClazzName);
            return null;
        }
    }
}
