package model;

import domen.Prijava;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */

public class ModelTabelePrijava extends AbstractTableModel {
    private List<Prijava> lista = new ArrayList<>();
    private String[] kolone = {"ID","Ime","Prezime", "JMBG","Datum","Smena","Pozicija", "Status"};
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public ModelTabelePrijava(List<Prijava> lista) {
        this.lista = lista;
    }
    
    
    
    @Override
    public int getRowCount() {
        return lista.size();
    }

    @Override
    public int getColumnCount() {
        return kolone.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Prijava p = lista.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return p.getId();
            case 1:
                return p.getIme();
            case 2:
                return p.getPrezime();
            case 3:
                return p.getJmbg();
            case 4:
                return p.getDatumVolontiranja().format(formatter);
            case 5:
                return p.getSmena();
            case 6:
                return p.getPozicija();
            case 7:
                return p.getStatus();
            default:
                return "GRESKA";
        }
        
    }

    @Override
    public String getColumnName(int column) {
        return kolone[column];
    }

    public List<Prijava> getLista() {
        return lista;
    }

    public void setLista(List<Prijava> lista) {
        this.lista = lista;
    }
    
}
