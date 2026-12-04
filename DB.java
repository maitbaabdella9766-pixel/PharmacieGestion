import java.sql.*;import java.util.*;import java.nio.file.*;
class DB {
 static Connection open()throws Exception{Properties p=new Properties();try(var in=Files.newInputStream(Path.of("db.properties"))){p.load(in);}return DriverManager.getConnection(p.getProperty("url"),p.getProperty("user"),p.getProperty("password"));}
 static PreparedStatement stmt(Connection c,String s,Object... a)throws SQLException{var p=c.prepareStatement(s);for(int i=0;i<a.length;i++)p.setObject(i+1,a[i]);return p;}
 static Object[][] rows(String s,Object... a)throws Exception{try(var c=open();var p=stmt(c,s,a);var r=p.executeQuery()){var l=new ArrayList<Object[]>();while(r.next()){Object[] v=new Object[r.getMetaData().getColumnCount()];for(int i=0;i<v.length;i++)v[i]=r.getObject(i+1);l.add(v);}return l.toArray(Object[][]::new);}}
 static void run(String s,Object... a)throws Exception{try(var c=open();var p=stmt(c,s,a)){p.executeUpdate();}}
}
