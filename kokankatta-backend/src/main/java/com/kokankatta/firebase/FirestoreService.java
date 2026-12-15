package com.kokankatta.firebase;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.Transaction;
import com.google.cloud.firestore.WriteBatch;
import com.google.cloud.firestore.WriteResult;
import com.kokankatta.common.exception.FirebaseIntegrationException;
import com.kokankatta.config.FirestoreConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class FirestoreService {

    private final FirestoreConfig firestoreConfig;

    public boolean isAvailable() {
        return firestoreConfig.isAvailable();
    }

    public Firestore client() {
        return firestoreConfig.getFirestore();
    }

    public CollectionReference collection(String collectionName) {
        return client().collection(collectionName);
    }

    public DocumentReference document(String collectionName, String documentId) {
        return collection(collectionName).document(documentId);
    }

    public <T> Optional<T> findById(String collectionName, String documentId, Class<T> valueType) {
        DocumentSnapshot snapshot = await(document(collectionName, documentId).get());
        if (!snapshot.exists()) {
            return Optional.empty();
        }
        return Optional.ofNullable(snapshot.toObject(valueType));
    }

    public DocumentSnapshot getSnapshot(String collectionName, String documentId) {
        return await(document(collectionName, documentId).get());
    }

    public WriteResult save(String collectionName, String documentId, Object data) {
        return await(document(collectionName, documentId).set(data));
    }

    public WriteResult update(String collectionName, String documentId, Map<String, Object> fields) {
        return await(document(collectionName, documentId).update(fields));
    }

    public WriteResult delete(String collectionName, String documentId) {
        return await(document(collectionName, documentId).delete());
    }

    public <T> List<T> query(Query query, Class<T> valueType) {
        QuerySnapshot querySnapshot = await(query.get());
        return querySnapshot.getDocuments().stream()
                .map(doc -> doc.toObject(valueType))
                .toList();
    }

    public List<WriteResult> runBatch(Consumer<WriteBatch> batchConsumer) {
        WriteBatch batch = client().batch();
        batchConsumer.accept(batch);
        return await(batch.commit());
    }

    public <T> T runTransaction(Function<Transaction, T> transactionFunction) {
        return await(client().runTransaction(transactionFunction::apply));
    }

    public <T> T await(ApiFuture<T> future) {
        try {
            return future.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new FirebaseIntegrationException("Firestore operation was interrupted", ex);
        } catch (ExecutionException ex) {
            throw new FirebaseIntegrationException("Firestore operation failed: " + ex.getMessage(), ex.getCause());
        }
    }
}
