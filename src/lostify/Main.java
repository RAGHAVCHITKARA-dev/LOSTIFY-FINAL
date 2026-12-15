package lostify;
public class Main {
    public static void main(String[] args) {
        try {
            DatabaseInitializer.initialize();
            InputHandler input=new InputHandler(); AuthService auth=new AuthService();
            if(args.length==1 && args[0].equals("--create-admin")) {
                auth.register(input.readText("Admin username: "),input.readPassword(),Role.ADMIN);
                System.out.println("Admin created."); return;
            }
            while(true) {
                System.out.println("\n=== LOSTIFY V2 ===\n1. Login\n2. Register\n3. Exit");
                try {
                    int choice=input.readInt("Choose: ",1,3);
                    if(choice==3) return;
                    String name=input.readText("Username: "); String password=input.readPassword();
                    if(choice==2) { auth.register(name,password,Role.STUDENT); System.out.println("Registered. Please login."); }
                    else {
                        User user=auth.login(name,password);
                        if(user.role()==Role.ADMIN) new AdminMenu(input).run();
                        else new MainMenu(input,user).run();
                    }
                } catch(java.util.NoSuchElementException e) { return; }
                catch(Exception e) { System.out.println("Error: "+e.getMessage()); }
            }
        } catch(Exception e) { System.err.println("Startup failed: "+e.getMessage()+". Check MySQL setup in README."); }
    }
}
