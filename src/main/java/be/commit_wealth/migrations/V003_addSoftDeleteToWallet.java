package be.commit_wealth.migrations;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.CollectionOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.PartialIndexFilter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.schema.JsonSchemaProperty;
import org.springframework.data.mongodb.core.schema.MongoJsonSchema;
import org.springframework.data.mongodb.core.validation.Validator;

@ChangeUnit(id= "add-soft-delete-to-wallet", order = "003", author = "FHX")
public class V003_addSoftDeleteToWallet {

    private static final String COLLECTION = "wallets";
    private static final String UNIQUE_NAME_IDX = "uniq_user_walletName_active";

    @Execution
    public void execution(MongoTemplate mongoTemplate) {
        mongoTemplate.updateMulti(
                Query.query(Criteria.where("deleted").exists(false)),
                new Update().set("deleted", false),
                COLLECTION);

        mongoTemplate.executeCommand(new Document("collMod", COLLECTION)
                .append("validator", Validator.schema(schemaV3()).toDocument())
                .append("validationLevel", "strict"));

        mongoTemplate.indexOps(COLLECTION).ensureIndex(
                new Index().on("userId", Sort.Direction.ASC)
                        .on("walletName", Sort.Direction.ASC)
                        .unique()
                        .named(UNIQUE_NAME_IDX)
                        .partial(PartialIndexFilter.of(Criteria.where("deleted").is(false))));

    }

    @RollbackExecution
    public void rollback(MongoTemplate mongoTemplate) {
        mongoTemplate.indexOps(COLLECTION).dropIndex(UNIQUE_NAME_IDX);
        mongoTemplate.executeCommand(new Document("collMod", COLLECTION)
                .append("validator", Validator.schema(V002_InitWalletSchema.schemaV2()).toDocument()));
        mongoTemplate.updateMulti(new Query(),
                new Update().unset("deleted").unset("deletedAt").unset("deletedBy"),
                COLLECTION);
    }

    static MongoJsonSchema schemaV3() {
        return MongoJsonSchema.builder()
                .required("userId", "walletName", "walletType", "startBalance", "deleted")
                .properties(
                        JsonSchemaProperty.string("userId"),
                        JsonSchemaProperty.string("walletName"),
                        JsonSchemaProperty.string("walletType"),
                        JsonSchemaProperty.decimal128("incomeTotal"),
                        JsonSchemaProperty.decimal128("expendTotal"),
                        JsonSchemaProperty.decimal128("startBalance"),
                        JsonSchemaProperty.decimal128("summary"),
                        JsonSchemaProperty.date("createdAt"),
                        JsonSchemaProperty.date("updatedAt"),
                        JsonSchemaProperty.string("createdBy"),
                        JsonSchemaProperty.string("updatedBy"),
                        JsonSchemaProperty.bool("deleted"),
                        JsonSchemaProperty.date("deletedAt"),
                        JsonSchemaProperty.string("deletedBy")
                ).build();
    }


}
