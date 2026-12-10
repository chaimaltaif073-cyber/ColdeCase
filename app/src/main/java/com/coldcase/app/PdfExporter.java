package com.coldcase.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;

public class PdfExporter {

    public static void exportReportToPdf(
            Context context,
            Case caseItem,
            Report report,
            int evidenceCount,
            int suspectCount,
            int witnessCount,
            int taskCount
    ) {
        PdfDocument document = new PdfDocument();
        int pageWidth = 595;
        int pageHeight = 842;

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint paint = new Paint();
        paint.setAntiAlias(true);

        // 1. HEADER BANNER
        paint.setColor(Color.parseColor("#1A2533"));
        canvas.drawRect(0, 0, pageWidth, 90, paint);

        paint.setColor(Color.parseColor("#D7B878"));
        paint.setStrokeWidth(3f);
        canvas.drawLine(0, 90, pageWidth, 90, paint);

        // Draw Badge icon if available
        try {
            Bitmap badge = BitmapFactory.decodeResource(context.getResources(), R.drawable.police_badge);
            if (badge != null) {
                Bitmap scaledBadge = Bitmap.createScaledBitmap(badge, 54, 60, true);
                canvas.drawBitmap(scaledBadge, 25, 15, paint);
            }
        } catch (Exception ignored) {
        }

        // Header Title Text
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#D7B878"));
        paint.setTextSize(12);
        paint.setFakeBoldText(true);
        canvas.drawText("REPUBLIQUE TUNISIENNE - POLICE JUDICIAIRE", 90, 32, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(18);
        paint.setFakeBoldText(true);
        canvas.drawText("RAPPORT D'ENQUÊTE / INVESTIGATION REPORT", 90, 56, paint);

        paint.setColor(Color.parseColor("#AAB7C7"));
        paint.setTextSize(10);
        paint.setFakeBoldText(false);
        canvas.drawText("SYSTEME CENTRAL COLDCASE", 90, 72, paint);

        // 2. REPORT METADATA BOX
        int startY = 115;
        paint.setColor(Color.parseColor("#F4F6F9"));
        RectF metaRect = new RectF(25, startY, pageWidth - 25, startY + 110);
        canvas.drawRoundRect(metaRect, 8, 8, paint);

        paint.setColor(Color.parseColor("#D7B878"));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        canvas.drawRoundRect(metaRect, 8, 8, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#182536"));
        paint.setTextSize(11);
        paint.setFakeBoldText(true);

        String caseNumber = caseItem != null ? caseItem.getCaseNumber() : "N/A";
        String caseTitle = caseItem != null ? caseItem.getTitle() : "N/A";

        canvas.drawText("AFFAIRE: " + caseTitle + " (" + caseNumber + ")", 40, startY + 25, paint);
        canvas.drawText("TITRE RAPPORT: " + report.getTitle(), 40, startY + 48, paint);
        canvas.drawText("ENQUÊTEUR: " + report.getInvestigator(), 40, startY + 71, paint);

        canvas.drawText("TYPE: " + report.getReportType(), 330, startY + 25, paint);
        canvas.drawText("DATE: " + report.getDate(), 330, startY + 48, paint);
        canvas.drawText("STATUT: " + report.getStatus(), 330, startY + 71, paint);

        // 3. REPORT CONTENT SECTION
        int contentY = startY + 135;
        paint.setColor(Color.parseColor("#8D3544"));
        paint.setTextSize(13);
        paint.setFakeBoldText(true);
        canvas.drawText("EXPOSÉ ET SYNTHÈSE DES RECHERCHES", 25, contentY, paint);

        paint.setColor(Color.parseColor("#34465B"));
        paint.setStrokeWidth(1.5f);
        canvas.drawLine(25, contentY + 6, pageWidth - 25, contentY + 6, paint);

        paint.setColor(Color.parseColor("#222222"));
        paint.setTextSize(11);
        paint.setFakeBoldText(false);

        String contentText = report.getContent();
        int textY = contentY + 28;
        if (contentText != null) {
            String[] lines = contentText.split("\n");
            for (String line : lines) {
                while (line.length() > 80) {
                    String sub = line.substring(0, 80);
                    canvas.drawText(sub, 25, textY, paint);
                    textY += 16;
                    line = line.substring(80);
                }
                canvas.drawText(line, 25, textY, paint);
                textY += 16;
                if (textY > startY + 360) break;
            }
        }

        // 4. STATISTICAL CHARTS & CURVES SECTION
        int chartY = Math.max(textY + 25, 430);

        paint.setColor(Color.parseColor("#182536"));
        paint.setTextSize(13);
        paint.setFakeBoldText(true);
        canvas.drawText("STATISTIQUES & ANALYSE D'AVANCEMENT DE L'ENQUÊTE", 25, chartY, paint);

        paint.setColor(Color.parseColor("#D7B878"));
        paint.setStrokeWidth(1.5f);
        canvas.drawLine(25, chartY + 6, pageWidth - 25, chartY + 6, paint);

        // A) BAR CHART
        int barStartY = chartY + 30;
        int maxVal = Math.max(1, Math.max(Math.max(evidenceCount, suspectCount), Math.max(witnessCount, taskCount)));

        int[] vals = {evidenceCount, suspectCount, witnessCount, taskCount};
        String[] labels = {"Preuves", "Suspects", "Témoins", "Tâches"};
        String[] colors = {"#355282", "#8D3544", "#526B85", "#D7B878"};

        int chartLeft = 40;
        int barWidth = 45;
        int barGap = 35;
        int maxBarHeight = 90;

        for (int i = 0; i < 4; i++) {
            int height = (int) (((float) vals[i] / maxVal) * maxBarHeight);
            if (height < 6) height = 6;

            int left = chartLeft + i * (barWidth + barGap);
            int top = barStartY + (maxBarHeight - height);
            int right = left + barWidth;
            int bottom = barStartY + maxBarHeight;

            paint.setColor(Color.parseColor(colors[i]));
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRect(left, top, right, bottom, paint);

            // Value label
            paint.setColor(Color.BLACK);
            paint.setTextSize(10);
            paint.setFakeBoldText(true);
            canvas.drawText(String.valueOf(vals[i]), left + 16, top - 4, paint);

            // Category label
            paint.setColor(Color.parseColor("#555555"));
            paint.setTextSize(9);
            paint.setFakeBoldText(false);
            canvas.drawText(labels[i], left + 4, bottom + 15, paint);
        }

        // B) PROGRESS TREND LINE CURVE CHART
        int curveLeft = 320;
        int curveStartY = barStartY;
        int curveWidth = 230;
        int curveHeight = 90;

        paint.setColor(Color.parseColor("#FAFAFA"));
        RectF curveBox = new RectF(curveLeft, curveStartY, curveLeft + curveWidth, curveStartY + curveHeight);
        canvas.drawRoundRect(curveBox, 6, 6, paint);

        paint.setColor(Color.parseColor("#CCCCCC"));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        canvas.drawRoundRect(curveBox, 6, 6, paint);

        // Draw grid lines
        paint.setColor(Color.parseColor("#E5E5E5"));
        canvas.drawLine(curveLeft + 10, curveStartY + 30, curveLeft + curveWidth - 10, curveStartY + 30, paint);
        canvas.drawLine(curveLeft + 10, curveStartY + 60, curveLeft + curveWidth - 10, curveStartY + 60, paint);

        // Draw trend curve
        Path curvePath = new Path();
        float p1x = curveLeft + 15, p1y = curveStartY + 75;
        float p2x = curveLeft + 70, p2y = curveStartY + 60;
        float p3x = curveLeft + 140, p3y = curveStartY + 35;
        float p4x = curveLeft + curveWidth - 15, p4y = curveStartY + 15;

        curvePath.moveTo(p1x, p1y);
        curvePath.cubicTo(p2x, p2y + 10, p3x - 20, p3y + 10, p4x, p4y);

        paint.setColor(Color.parseColor("#8D3544"));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3f);
        canvas.drawPath(curvePath, paint);

        // Draw points on curve
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#D7B878"));
        canvas.drawCircle(p1x, p1y, 4, paint);
        canvas.drawCircle(p2x, p2y, 4, paint);
        canvas.drawCircle(p3x, p3y, 4, paint);
        canvas.drawCircle(p4x, p4y, 4, paint);

        paint.setColor(Color.parseColor("#333333"));
        paint.setTextSize(9);
        paint.setFakeBoldText(true);
        canvas.drawText("Courbe de progression de l'enquête", curveLeft + 20, curveStartY + curveHeight + 15, paint);

        // 5. FOOTER & OFFICIAL SEAL
        int footerY = 790;
        paint.setColor(Color.parseColor("#888888"));
        paint.setTextSize(9);
        paint.setFakeBoldText(false);
        canvas.drawText("Document officiel généré par le Système ColdCase • Confidentiel", 25, footerY, paint);

        paint.setColor(Color.parseColor("#8D3544"));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        canvas.drawCircle(pageWidth - 65, footerY - 20, 25, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(7);
        paint.setFakeBoldText(true);
        canvas.drawText("OFFICIEL", pageWidth - 80, footerY - 22, paint);
        canvas.drawText("COLDCASE", pageWidth - 83, footerY - 12, paint);

        document.finishPage(page);

        // Save PDF to file
        try {
            File dir = context.getExternalFilesDir("reports");
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }

            File pdfFile = new File(dir, "Rapport_" + report.getId() + "_" + System.currentTimeMillis() + ".pdf");
            FileOutputStream fos = new FileOutputStream(pdfFile);
            document.writeTo(fos);
            document.close();
            fos.close();

            Toast.makeText(context, "PDF généré: " + pdfFile.getName(), Toast.LENGTH_LONG).show();
            openPdfFile(context, pdfFile);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Erreur génération PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private static void openPdfFile(Context context, File pdfFile) {
        try {
            Uri uri = FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".provider",
                    pdfFile
            );

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(intent, "Open PDF Report"));
        } catch (android.content.ActivityNotFoundException e) {
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
                    .setTitle("PDF Reader Required")
                    .setMessage("No application available to view PDF files. The PDF file is saved at:\n\n" + pdfFile.getAbsolutePath())
                    .setPositiveButton("OK", null)
                    .show();
        } catch (Exception e) {
            Toast.makeText(context, "PDF saved at: " + pdfFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
        }
    }
}
