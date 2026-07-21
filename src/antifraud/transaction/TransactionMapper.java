package antifraud.transaction;

import antifraud.transaction.dto.TransactionRequest;
import antifraud.transaction.dto.TransactionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "feedback", ignore = true)
    Transaction toEntity(TransactionRequest request, Transaction.Result result);

    @Mapping(target = "transactionId", source = "id")
    @Mapping(target = "feedback", source = "feedback", qualifiedByName = "feedbackToString")
    TransactionResponse toResponse(Transaction transaction);

    @Named("feedbackToString")
    default String feedbackToString(Transaction.Feedback feedback) {
        return feedback == null ? "" : feedback.name();
    }
}
