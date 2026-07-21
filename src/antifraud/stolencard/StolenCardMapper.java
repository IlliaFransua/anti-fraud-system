package antifraud.stolencard;

import antifraud.stolencard.dto.StolenCardResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StolenCardMapper {

    StolenCardResponse toResponse(StolenCard stolenCard);
}
