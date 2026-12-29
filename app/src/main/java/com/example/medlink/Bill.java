package com.example.medlink;
import com.google.firebase.Timestamp;
public class Bill { public String billId, requestId, pharmacyUid, pharmacyName, patientUid, patientName, doctorUid, doctorName, prescriptionId, invoiceNumber, amount, tax, discount, notes, status, cloudinaryUrl, cloudinaryPublicId, cloudinaryFolder, fileName, fileType; public long fileSize; public Double totalAmount; public Timestamp createdAt, updatedAt, sentAt; public Bill() {} }
