package lostify;
import java.io.*;
import java.nio.file.*;
public class ReportExporter {
    public void export(ItemManager items,Path file) throws IOException {
        try(BufferedWriter w=Files.newBufferedWriter(file)) {
            w.write("ID,Type,Name,Category,Colour,Location,Date,Status\n");
            for(ItemReport i:items.getAll()) {
                String[] fields={i.getId(),i.getReportType(),i.getName(),i.getCategory(),i.getColour(),i.getLocation(),i.getDate(),i.getStatus().name()};
                for(int n=0;n<fields.length;n++) { if(n>0) w.write(","); w.write(quote(fields[n])); } w.newLine();
            }
        }
    }
    static String quote(String s) { if(s.matches("(?s)^[=+@\\-\\t\\r].*")) s="'"+s; return "\""+s.replace("\"","\"\"")+"\""; }
}
