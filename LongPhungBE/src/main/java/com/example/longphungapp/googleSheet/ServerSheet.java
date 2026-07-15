//package com.example.longphungapp.googleSheet;
//
//import com.google.api.services.sheets.v4.Sheets;
//import com.google.api.services.sheets.v4.model.ValueRange;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class ServerSheet {
//
//    private final Sheets sheets;
//
//    public List<List<Object>> readSheet(String spreadsheetId, String range) {
//        try {
//            ValueRange response = sheets.spreadsheets().values()
//                    .get(spreadsheetId, range)
//                    .execute();
//
//            return response.getValues();
//        } catch (Exception e) {
//            throw new RuntimeException("Read sheet failed", e);
//        }
//    }
//}
