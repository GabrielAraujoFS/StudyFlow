import com.studyflow.service.Planejador;
import java.time.LocalDate;
import java.util.*;
public class PlanejadorRegression {
  public static void main(String[] a){
    LocalDate d=LocalDate.of(2026,11,9);
    if (!(Planejador.calcularScore(1,5,3,180)>Planejador.calcularScore(20,5,3,180))) throw new AssertionError("prioridade");
    Map<Integer,Integer> cap=new HashMap<>(); for(int i=1;i<=7;i++) cap.put(i,90);
    var out=Planejador.distribuir(List.of(new Planejador.Item(1L,220,d.plusDays(3))), d, cap, Map.of());
    if (out.blocos().stream().mapToInt(Planejador.Bloco::minutos).sum()!=220) throw new AssertionError("alocacao");
    if (!out.naoAlocado().isEmpty()) throw new AssertionError("tempo pendente");
    System.out.println("PASSOU: 3 verificações diretas do Planejador (prioridade, alocação, sem sobra)");
  }
}
