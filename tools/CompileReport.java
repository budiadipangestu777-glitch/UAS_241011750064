import net.sf.jasperreports.engine.*;
class CompileReport {
    public static void main(String[] args) throws Exception {
        JasperCompileManager.compileReportToFile("src/report/LaporanKendaraan.jrxml");
    }
}
