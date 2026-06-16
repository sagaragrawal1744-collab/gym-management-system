package com.sagaragrawal.gymmanagementsystem.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.sagaragrawal.gymmanagementsystem.model.Member;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ExcelService {

    public byte[] exportMembers(List<Member> members) throws Exception {

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Members");

        Row header = sheet.createRow(0);

        header.createCell(0).setCellValue("Name");
        header.createCell(1).setCellValue("Phone");
        header.createCell(2).setCellValue("Plan");
        header.createCell(3).setCellValue("Join Date");
        header.createCell(4).setCellValue("Expiry Date");
        header.createCell(5).setCellValue("Amount Paid");
        header.createCell(6).setCellValue("Payment Date");
        header.createCell(7).setCellValue("Status");

        int rowNum = 1;

        for(Member m : members){

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(m.getName());
            row.createCell(1).setCellValue(m.getPhone());
            row.createCell(2).setCellValue(m.getPlan());

            // Safe null checks
            if(m.getJoinDate() != null)
                row.createCell(3).setCellValue(m.getJoinDate().toString());
            else
                row.createCell(3).setCellValue("");

            if(m.getExpiryDate() != null)
                row.createCell(4).setCellValue(m.getExpiryDate().toString());
            else
                row.createCell(4).setCellValue("");

            row.createCell(7).setCellValue(m.getStatus());
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }
}