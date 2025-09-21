package edu.bupt.wangfu.role.manager.util;
import org.python.core.*;

import org.python.util.PythonInterpreter;

public class FlowDown{

    public static void main(String[] args) {

        PythonInterpreter inter = new PythonInterpreter();

//指定Python函数文件的路径

        String pythonFunc = "D:\\Study\\Python_project\\P4\\tutorials\\exercises\\p4runtime\\mycontroller.py";

        inter.execfile(pythonFunc);

//获取函数名test

        PyFunction pyf = inter.get("main", PyFunction.class);

//向函数中传递参数并获取返回结果

        /*PyObject res = pyf.__call__(Py.newInteger(2), Py.newInteger(3));

        System.out.print(res);

        inter.cleanup();

        inter.close();*/

    }
}
