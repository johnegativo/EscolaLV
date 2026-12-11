package br.edu.lojavirtual.relatorio;

import br.edu.lojavirtual.modelo.dao.ConnectionFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Executa somente consultas do catálogo e exporta os dados em PDF ou XLSX. */
public class ServicoRelatorio {
    private List<Map<String, Object>> consultar(DefinicaoRelatorio relatorio) throws Exception {
        List<Map<String, Object>> linhas = new ArrayList<>();
        try (Connection con = ConnectionFactory.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(relatorio.getSql());
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> linha = new HashMap<>();
                for (int i=1; i<=meta.getColumnCount(); i++) linha.put("c"+i, rs.getObject(i));
                linhas.add(linha);
            }
        }
        return linhas;
    }

    public void exportarPdf(DefinicaoRelatorio relatorio, OutputStream saida) throws Exception {
        if (relatorio.getMetodo() != DefinicaoRelatorio.Metodo.JASPER) throw new IllegalArgumentException("Este relatório é exportado em Excel pela abordagem Apache POI.");
        try (InputStream modelo = getClass().getResourceAsStream("/relatorios/tabela.jrxml")) {
            if (modelo == null) throw new IllegalStateException("Modelo Jasper não encontrado.");
            JasperReport compilado = JasperCompileManager.compileReport(modelo);
            Map<String, Object> parametros = new HashMap<>();
            parametros.put("TITULO", relatorio.getTitulo());
            for (int i=0; i<5; i++) parametros.put("CAB"+(i+1), i < relatorio.getColunas().size() ? relatorio.getColunas().get(i) : "");
            List<Map<String, ?>> dadosJasper = new ArrayList<>(consultar(relatorio));
            JasperPrint print = JasperFillManager.fillReport(compilado, parametros, new JRMapCollectionDataSource(dadosJasper));
            JasperExportManager.exportReportToPdfStream(print, saida);
        } catch (JRException e) { throw new IOException("Não foi possível gerar o PDF Jasper.", e); }
    }

    public void exportarExcel(DefinicaoRelatorio relatorio, OutputStream saida) throws Exception {
        List<Map<String, Object>> linhas = consultar(relatorio);
        try (XSSFWorkbook livro = new XSSFWorkbook()) {
            XSSFSheet planilha = livro.createSheet("Relatório");
            CellStyle titulo = livro.createCellStyle(); titulo.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex()); titulo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            CellStyle cabecalho = livro.createCellStyle(); cabecalho.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex()); cabecalho.setFillPattern(FillPatternType.SOLID_FOREGROUND); cabecalho.setBorderBottom(BorderStyle.THIN);
            CellStyle dados = livro.createCellStyle(); dados.setAlignment(HorizontalAlignment.LEFT);
            Cell celulaTitulo = planilha.createRow(0).createCell(0); celulaTitulo.setCellValue(relatorio.getTitulo()); celulaTitulo.setCellStyle(titulo);
            var linhaCabecalho = planilha.createRow(2);
            for (int c=0;c<relatorio.getColunas().size();c++) { Cell cell=linhaCabecalho.createCell(c); cell.setCellValue(relatorio.getColunas().get(c)); cell.setCellStyle(cabecalho); }
            int linha = 3;
            for (Map<String,Object> valores: linhas) { var atual=planilha.createRow(linha++); for(int c=0;c<relatorio.getColunas().size();c++){ Cell cell=atual.createCell(c); Object valor=valores.get("c"+(c+1)); cell.setCellValue(valor == null ? "" : String.valueOf(valor)); cell.setCellStyle(dados); } }
            planilha.createFreezePane(0,3); planilha.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(2, Math.max(2, linha-1), 0, relatorio.getColunas().size()-1));
            for(int c=0;c<relatorio.getColunas().size();c++) planilha.autoSizeColumn(c);
            livro.write(saida);
        }
    }
}
