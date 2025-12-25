// ISessionService.aidl
package milos.markovic;

// Declare any non-default types here with import statements

interface ISessionService {
    /**
     * Demonstrates some basic types that you can use as parameters
     * and return values in AIDL.
     */
    //void basicTypes(int anInt, long aLong, boolean aBoolean, float aFloat,
      //      double aDouble, String aString);

          /**
           * Pokreće periodičnu proveru sesija u bazi i slanje notifikacija.
           */
          void startCheckingSessions();

          /**
           * Zaustavlja proveru sesija i gasi nit u servisu.
           */
          void stopCheckingSessions();
}