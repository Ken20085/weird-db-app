package controller;

public class AppController {
    /*
    This is where app logic code goes
    - the menus
    - the calls are processed here, we just call them from the other "controller" scripts
    - think of this as the main for now on with allat loops n shit for logging in, selecting a menu,
      doing stuff, etc.
    - like in main for classic programs
     */

    private TripController controller;
    private String adminPass;

    public AppController(TripController controller) {

        this.controller = controller;
        this.adminPass = "admin123";
        
        runProgram();
    }
    
    public void runProgram()
    {
        int loginChoice = -888, menuChoice = -888, adminPassChoice = -888;

        // pick whether to login as admin or traveler

        while (loginChoice != 0)
        {

            loginChoice = -888;
            menuChoice = -888;
            adminPassChoice = -888;

            loginChoice = controller.login(true);

            while ( !( loginChoice >= 0 && loginChoice <= 2) )
            {
                loginChoice = controller.login(false);
            }
    
            // 1 is traveller else is admin
            if (loginChoice == 1)
            {
                while (menuChoice != 0)
                {
                    menuChoice = controller.selectMenu(true);

                    while (menuChoice < 0 || menuChoice > 4)
                    {
                        menuChoice = controller.selectMenu(false);
                    }

                    // traveller logic
                }
            }
            else if (loginChoice == 2)
            {
                while (adminPassChoice != 0)
                {
                    adminPassChoice = controller.adminLogin(adminPass, true);

                    while (adminPassChoice == -1)
                        adminPassChoice = controller.adminLogin(adminPass, false);

                    // admin logic
               }
            }
        }
    }
}
