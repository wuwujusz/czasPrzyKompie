import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main{

    private static LocalDateTime startSession = null;
    private static final String FILE_NAME = "sessions.txt";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);

        while(true){
            System.out.println("\nTIME LOG");
            System.out.println("1. Rozpocznij sesję");
            System.out.println("2. Zakończ sesję");
            System.out.println("3. Pokaż liste sesji");
            System.out.println("4. Wyjdź");
            System.out.print("Wybór: ");

            String choice = scanner.nextLine();

            try{
                switch(choice){
                    case "1":
                        startSession();
                        break;
                    case "2":
                        endSession();
                        break;
                    case "3":
                        showHistory();
                        break;
                    case "4":
                        System.out.println("Zamykanie programu...");
                        return;
                    default:
                        System.out.println("Niepoprawny wybór.");
                }

            }catch(Exception e){
                System.out.println("Błąd: " + e.getMessage());
            }finally{
                System.out.println("Operacja zakończona.");
            }
        }
    }

    private static void startSession(){
        if(startSession != null){
            throw new IllegalStateException("Sesja trwa.");
        }

        startSession = LocalDateTime.now();
        System.out.println("Sesja zaczęta o: " + startSession.format(FORMATTER));
    }

    private static void endSession(){
        if(startSession == null){
            throw new IllegalStateException("Nie ma sesji.");
        }

        LocalDateTime endSession = LocalDateTime.now();
        long minutes = Duration.between(startSession, endSession).toMinutes();

        System.out.println("Sesja zakończona o: " + endSession.format(FORMATTER));
        System.out.println("Sesja trwała przez: " + minutes + " minut");

        saveSession(startSession, minutes);

        startSession = null;
    }

    private static void saveSession(LocalDateTime start, long duration){
        try(FileWriter fw = new FileWriter(FILE_NAME, true)){
            fw.write("[" + start.format(FORMATTER)+ "] Sesja trwała: "
                    + duration + " minut\n");
        }catch(IOException e){
            System.out.println("Błąd zapisu: " + e.getMessage());
        }
    }

    private static void showHistory(){
        File file = new File(FILE_NAME);

        if(!file.exists()){
            System.out.println("Brak zapisanych sesji.");
            try{
                file.createNewFile();
            }catch(IOException e){
                System.out.println("Nie udało się utworzyć pliku.");
            }
            return;
        }

        System.out.println("\n HISTORIA SESJI");

        try(BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;
            boolean empty = true;

            while((line = br.readLine())!= null){
                System.out.println(line);
                empty = false;
            }

            if(empty){
                System.out.println("Brak zapisanych sesji.");
            }

        }catch(IOException e){
            System.out.println("Błąd odczytu: " + e.getMessage());
        }
    }
}