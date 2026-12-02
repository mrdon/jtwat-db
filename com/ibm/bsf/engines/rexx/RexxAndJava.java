package com.ibm.bsf.engines.rexx;

import java.util.*;
import java.io.*;
import java.lang.reflect.*;
import com.ibm.bsf.*;
import com.ibm.bsf.util.*;
import com.ibm.bsf.util.type.*;


/**
  * This class manages the calls from Rexx or Object Rexx into Java.
  *
  *
  *<pre>
  *  RexxAndJava.java - this class relays Java and (Object) Rexx
  *  Copyright (C) 2001 Rony G. Flatscher
  *
  *  This library is free software; you can redistribute it and/or
  *  modify it under the terms of the GNU Lesser General Public
  *  License as published by the Free Software Foundation; either
  *  version 2.1 of the License, or (at your option) any later version.
  *
  *  This library is distributed in the hope that it will be useful,
  *  but WITHOUT ANY WARRANTY; without even the implied warranty of
  *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
  *  Lesser General Public License for more details.
  *
  *  You should have received a copy of the GNU Lesser General Public
  *  License along with this library; if not, write to the Free Software
  *  Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
  *
  *  The following URL may be available for further information:
  *
  *     <a href="http://www.gnu.org/copyleft/lesser.html">http://www.gnu.org/copyleft/lesser.html</a>
  *</pre>
  *
  * @version 0.9.93, 2001-06-02
  * @since 2001-03-01 by Rony G. Flatscher
  * @author Rony G. Flatscher (University of Essen &amp; WU Wien University)
  * @author Peter Kalender (Oct 2000 to Feb 2001, University of Essen)
  */

class RexxAndJava {
    /** Defines the name of DLL to be used to resolve the native functions. */
    static final protected String DLL_NAME = "bin/BSF4Rexx.dll";
    static final protected String REXX_DLL_NAME = "bin/regina.dll";
	

    /** Defines the string to indicate an 'eventText'. */
    static final protected String EVENT_TEXT = "<eventText>";


    /** Defines the string which represents <code>null</code>, by default
        <code>&quot;.NIL&quot;</code>. Arguments given by Rexx can in addition
        be indicated to be <code>null</code> by merely omitting them on the Rexx side.
      */
    static protected String null4Rexx = ".NIL";


    /** Allows Synchronized access to the vector storing the
      * text sent by the eventListeners.
      */
    protected SyncPutGet eventTextList=new SyncPutGet() ;


    /** Load the DLL, which allows interfacing Java with Rexx or Object Rexx. */
    static
    {
	  File dll = new File(REXX_DLL_NAME);	
        System.load( dll.getAbsolutePath() );
	  dll = new File(DLL_NAME);	
        System.load( dll.getAbsolutePath() );
    }


    /** Stores the BSF manager. */
    BSFManager mgr;

    /** Stores the Rexx engine. */
    BSFEngine  RexxEngine;

    /** Stores the eventTextVector. */

    /** Stores the number of references from Object Rexx to Java objects using
      * <code>beanName</code> as the key. This way it becomes possible for the
      * Object Rexx implementation using <code>&quot;BSF.cls&quot;</code> to
      * transparently create Object Rexx proxy objects, if objects are returned
      * from Java method invocations and to transparently unregister them, when
      * the Object Rexx proxy objects are garbage collected.
      */
    Hashtable orxReferences = new Hashtable();


    /**
      * To store the default TypeConvertorRegistry, if needed.
      */
    TypeConvertorRegistry glob_tcr = null;


    /** Constructor to receive and store the BSF manager and the Rexx engine. */
    RexxAndJava (BSFManager mgr, BSFEngine rengine)


    {
        this.mgr             = mgr;     //the current BSFManager
        this.RexxEngine = rengine; //the current RexxEngine

// debug (or pre-registering it?)
// mgr.registerBean("rgf.Class", Class.class);
    }


    /** This native method makes sure that the function 'BSF' is
      * registered with Rexx, making it thereby available to all
      * Rexx and Object Rexx programs, called from Java.
      */
    public native int jniRegisterBSF ();        // changed to int (---rgf, 2001-05-25)


    /** This native method kills the current script
      */
    public native int jniRexxStop ();        



    /** This native method Calls the Rexx interpreter,
      * having it execute the passed in
      * <em>script</em> with the given array of arguments.
      *
      * @param script a String consisting of Rexx statements separated by
      *               by line-end characters (';' or CR-LF).
      *
      * @param args an array of Strings representing the arguments
      *               or <code>null</code>, if no arguments are available.
      *
      * @return a String containing the result or <code>null</code>, if
      *         no result is returned or the Rexx interpreter stopped
      *         execution due to a runtime error.
      */
    public native String jniRexxStart (String script, String[] args);



        // define the constants for the desired function
private static final int           ADD_EVENT_LISTENER  =  1  ;
private static final int           ARRAY_AT            =  2  ;
private static final int           ARRAY_LENGTH        =  3  ;
private static final int           ARRAY_PUT           =  4  ;
private static final int           EXIT                =  5  ;
private static final int           GET_FIELD_VALUE     =  6  ;
private static final int           GET_PROPERTY_VALUE  =  7  ;
private static final int           GET_STATIC_VALUE    =  8  ;
private static final int           INVOKE              =  9  ;
private static final int           LOOKUP_BEAN         =  10 ;
private static final int           POLL_EVENT_TEXT     =  11 ;
private static final int           POST_EVENT_TEXT     =  12 ;
private static final int           REGISTER_BEAN       =  13 ;
private static final int           SET_FIELD_VALUE     =  14 ;
private static final int           SET_PROPERTY_VALUE  =  15 ;
private static final int           SET_REXX_NULL_STRING=  16 ;
private static final int           UNREGISTER_BEAN     =  17 ;
private static final int           SLEEP               =  18 ;

        // define the constant strings for the function names passed from Rexx
private static final String STRING_ADD_EVENT_LISTENER  = "addEventListener" ;
private static final String STRING_ARRAY_AT            = "arrayAt"          ;
private static final String STRING_ARRAY_LENGTH        = "arrayLength"      ;
private static final String STRING_ARRAY_PUT           = "arrayPut"         ;
private static final String STRING_EXIT                = "exit"             ;
private static final String STRING_GET_FIELD_VALUE     = "getFieldValue"    ;
private static final String STRING_GET_PROPERTY_VALUE  = "getPropertyValue" ;
private static final String STRING_GET_STATIC_VALUE    = "getStaticValue"   ;
private static final String STRING_INVOKE              = "invoke"           ;
private static final String STRING_LOOKUP_BEAN         = "lookupBean"       ;
private static final String STRING_POLL_EVENT_TEXT     = "pollEventText"    ;
private static final String STRING_POST_EVENT_TEXT     = "postEventText"    ;
private static final String STRING_REGISTER_BEAN       = "registerBean"     ;
private static final String STRING_SET_FIELD_VALUE     = "setFieldValue"    ;
private static final String STRING_SET_PROPERTY_VALUE  = "setPropertyValue" ;
private static final String STRING_SET_REXX_NULL_STRING= "setRexxNullString";
private static final String STRING_UNREGISTER_BEAN     = "unregisterBean"   ;
private static final String STRING_SLEEP               = "sleep"            ;


    /** Entry point for Rexx calls into Java. This method carries out
      * all the necessary type conversions and finally calls/invokes the
      * indicated Java method.
      *
      * <p>If a call needs to indicate arguments meant for invoking a Java
      * method, than the following characters must be used for hinting
      * at the type of the argument immediately preceding the respective
        argument (minimum letters needed are uppercased):
      *
      *<p>

        <table border="1" cellpadding="3" cellspacing="0" align="center">
        <tr class="TableHeadingColor">
        <td> <strong> TypeIndicator</strong>
        <td> <strong> Following Argument is of Type:
             </strong>

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>BO</strong>olean&quot; </code>
        <td> <code> &quot;boolean&quot;</code> i.e. the value <code>0</code> (false) or <code>1</code> (true)

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>BY</strong>te&quot; </code>
        <td> <code> &quot;byte&quot;</code> a byte value

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>C</strong>har&quot; </code>
        <td> <code> &quot;char&quot;</code> i.e. a single (UTF8) character

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>D</strong>ouble&quot; </code>
        <td> <code> &quot;double&quot;</code> a double value

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>F</strong>loat&quot; </code>
        <td> <code> &quot;float&quot;</code> a float value

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>I</strong>nt&quot; </code>
        <td> <code> &quot;int&quot;</code> an integer value

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>L</strong>ong&quot; </code>
        <td> <code> &quot;long&quot;</code> a long value

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>O</strong>bject&quot; </code>
        <td> &quot;Object&quot; an Object which must be registered already

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>SH</strong>ort&quot; </code>
        <td> <code> &quot;short&quot;</code> a short value

        <tr class="TableRowColor"><!-- table row -->
        <td> <code> &quot;<strong>ST</strong>ring&quot; </code>
        <td> <code> &quot;String&quot;</code> a string value (UTF8)


        </table>
        <p>

      * Hence, arguments for Java methods therefore must be given
      * in pairs by Rexx: first the type followed by the argument.
      *
      *  <p>The call syntax from Rexx looks like, e.g.:
      *
      * <pre>
      *    call BSF "FunctionName", "argument1", "argument2", "", ...
      * or:
      *    a=BSF("FunctionName", "argument1", "argument2", ...)
      * </pre>
      *
      *
      * <p>The following BSF methods are made available to Rexx and
      * can therefore be indicated as the first argument to the 'BSF'
      * call from Rexx:
      * <p>
      *
        <table border="1" cellpadding="3" cellspacing="0">
        <tr class="TableHeadingColor">
        <td> <strong>FunctionName </strong>
        <td> <strong> Argument     </strong>
        <td> <strong> Description  </strong>


        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code> &quot;addEventListener&quot; </code>
        <td colspan="2">Adds an event listener to a bean and defines the <code>eventText</code>
                        to be generated. These generated texts can be retrieved with the
                        function <code>pollEventText</code>.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Mandatory, name of a registered bean which should get monitored.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>eventSetName </code>
        <td> Mandatory, name of the set the event belongs to. This name is used
             to create an event adapter at runtime.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>filter </code>
        <td> Mandatory, name of the actual event which should cause a notification.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>eventText </code>
        <td> Mandatory, text which should be sent by this event listener, each
             time the event occurs.



        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code> &quot;arrayAt&quot; </code>
        <td colspan="2">Allows accessing a Java array element, supporting one
                        through five array dimensions.
                        <br>Returns the Java object at the indicated array element,
                            or <code>null</code>, if no object is stored there.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>arrayObject </code>
        <td> Mandatory, name of a registered arrayObject (received by Java).

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx1 </code>
        <td> Mandatory, integer indicating the position in dimension 1.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx2 </code>
        <td> Mandatory, integer indicating the position in dimension 2.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx3 </code>
        <td> Mandatory, integer indicating the position in dimension 3.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx4 </code>
        <td> Mandatory, integer indicating the position in dimension 4.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx5 </code>
        <td> Mandatory, integer indicating the position in dimension 5.




        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code> &quot;arrayLength&quot; </code>
        <td colspan="2">Returns the 'lenght' of the <code>arrayObject</code>.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>arrayObject </code>
        <td> Mandatory, name of a registered arrayObject (received by Java).







        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code> &quot;arrayPut&quot; </code>
        <td colspan="2">Allows to put a new value into a Java array element at the
                        indicated position, supporting one
                        through five array dimensions.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>arrayObject </code>
        <td> Mandatory, name of a registered arrayObject (received by Java).


        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>typeIndicator </code>
        <td> Type indicator for <code>newValue</code>

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>newValue </code>
        <td> The new value to be set at the indicated position in the array.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx1 </code>
        <td> Mandatory, integer indicating the position in dimension 1.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx2 </code>
        <td> Mandatory, integer indicating the position in dimension 2.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx3 </code>
        <td> Mandatory, integer indicating the position in dimension 3.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx4 </code>
        <td> Mandatory, integer indicating the position in dimension 4.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>idx5 </code>
        <td> Mandatory, integer indicating the position in dimension 5.






        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;exit&quot; </code>
        <td colspan="2">Terminates the Java Virtual Machine. Allows Rexx
                        to shut down the JVM (and thereby Rexx as well).
                        In order for Rexx being able to shutdown properly
                        itself, the termination of the JVM is delayed by
                        <code>time2wait</code>.

                        <br>Returns the string
                        <code>&quot;SHUTDOWN,&nbsp;REXX&nbsp;!&quot;</code>.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>retVal</code>
        <td> Optional integer return value. If omitted, then &quot;0&quot;
             will be used as argument for the <code>System.exit(n)</code> call.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>time2wait</code>
        <td> Optional number of milliseconds (msecs) to wait until the JVM will
             be terminated. This allows Rexx to shutdown (clean up) its side as
             well. Default value, if omitted: <code>100</code>, i.e. 100 msecs,
             i.e. 1/10th second.



        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;getFieldValue&quot; </code>
        <td colspan="2">Looks up a <em>public</em> field of the registered
                        object.
                        <br>Returns the value of the field.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Mandatory, name of the object to be looked up.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>fieldName </code>
        <td> Mandatory, name of the <em>public</em> field of the object.






        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;getPropertyValue&quot; </code> <strong>(untested!)</strong>
        <td colspan="2">Looks up a <em>property</em> of the registered
                        <em>Java Bean</em> object.
                        <br>Returns the value of the property.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Mandatory, name of the Java Bean object to be looked up.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>propertyName </code>
        <td> Mandatory, name of the Java Bean <em>property</em>.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>index </code>
        <td> Mandatory, <code>null</code>, if Java Bean property is not indexed,
             a valid integer number else.






        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;getStaticValue&quot; </code>
        <td colspan="2">Looks up a <em>public static</em> field of the
                        given class or interface. This function does <em>not instantiate</em>
                        the class (would not be possible for abstract classes
                        or interfaces).
                        <br>Returns the value of the public static field.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>className </code>
        <td> Mandatory, name of the class, abstract class or interface to be looked up.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>fieldName </code>
        <td> Mandatory, name of the <em>public static</em> field of the object.






        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;invoke&quot; </code>
        <td colspan="2">Invokes (calls) the method with the given arguments
                        on the bean.
                        <br>Returns the result of the method invocation or
                            <code>null</code>.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Mandatory, name of a registered bean on which the method (function)
             should get invoked.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>methodName </code>
        <td> Mandatory, name of the method which should get invoked.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>typeIndicator </code>
        <td> Type indicator for argument #1 (if given).

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>arg </code>
        <td> The argument #1 itself (if given).

        <tr class="TableRowColor"><!-- table row -->
        <td >
        <td colspan="2"> <em>Any additional arguments must be given in pairs of
                       &quot;argType&quot; and &quot;arg&quot; as well.</em>




        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;lookupBean&quot; </code>
        <td colspan="2">Looks up an object in the BSF
            manager object registry. (Allows for retrieving pre-<em>declared
            beans</em> as well.)
            <br>Returns the object or <code>null</code>, if not found.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Mandatory, name of the object to be looked up. Returns
             the object rendered to a string or <code>null</code>, if not found.






        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;pollEventText&quot; </code>
        <td colspan="2">Polls for the eventText defined in the above function
                        &quot;<code>addEventListener</code>&quot;, placed
                        into a queue by the appropriate event listeners.

                        If no timeout value is supplied, &quot;0&quot;
                        will be used, which blocks the return of this function
                        (forever) until some text is available for return.

                        <br>Returns available <code>eventText</code>, or if a
                            timeout occurred while waiting <code>null</code>.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>timeOut </code>
        <td> Optional, timeout in milliseconds, i.e. time to wait for
             an <code>eventText</code> to appear, before returning.






        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code> &quot;postEventText&quot; </code>
        <td colspan="2">Adds <code>eventText</code> to the <code>eventText</code> vector (list),
                        can be retrieved via <code>pollEventText</code>.
                       <br>Returns the received <code>eventText</code>

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>eventText </code>
        <td> Mandatory, text which should be put into the <code>eventText</code> vector.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>priority </code>
        <td> Optional, priority level of <code>eventText</code>, can be one of:
          *        <p><ul>
                   <li>&quot;<code>2</code>&quot;: high ('alarm level') priority.
                   <li>&quot;<code>1</code>&quot;: normal (<strong>default</strong>) priority, and
                   <li>&quot;<code>0</code>&quot;: low ('batch level') priority,
                   </ul>



        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;registerBean&quot; </code>
        <td colspan="2">Creates a new object (instantiating the given Java class
                        with the given arguments) and registers it using the
                        given <em>beanName</em>.
                        <br>Returns <em>beanName</em>
                        (always use this returned beanName for looking up the
                        object in the registry).


        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Name of the object to be created and registered.
             if no name is given (empty string or <code>null</code>)
             then a unique one will be created and returned;
             the code to create the unique name is the same
             as the documented &quot;Object.hashCode()&quot;:
             <br><code>
             o.getClass().getName() + &quot;@&quot;
             + Integer.toHexString(o.hashCode())</code>.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanType</code>
        <td> Mandatory, type (Java class name) of the bean (Java object) to be
             created and registered.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>typeIndicator </code>
        <td> Type indicator for the optional argument.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>arg </code>
        <td> The optional argument itself.

        <tr class="TableRowColor"><!-- table row -->
        <td >
        <td colspan="2"> <em>Any additional arguments must be given in pairs of
                       &quot;argType&quot; and &quot;arg&quot; as well.</em>





        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;setFieldValue&quot; </code>
        <td colspan="2">Looks up a <em>public</em> field of the registered
                        object.
                        <br>Returns the new value of the field.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Mandatory, name of the object to be looked up.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>fieldName </code>
        <td> Mandatory, name of the <em>public</em> field of the object.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>typeIndicator </code>
        <td> Type indicator for the immediately following argument
             (<code>newValue</code>).

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>newValue </code>
        <td> The new value the field gets set to.






        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;setPropertyValue&quot; </code> <strong>(untested!)</strong>
        <td colspan="2">Looks up a <em>property</em> of the registered
                        <em>Java Bean</em> object.
                        <br>Returns the new value of the property.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Mandatory, name of the Java Bean object to be looked up.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>propertyName </code>
        <td> Mandatory, name of the Java Bean <em>property</em>.


        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>index </code>
        <td> Mandatory, <code>null</code>, if Java Bean property is not indexed,
             a valid integer number else.

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>typeIndicator </code>
        <td> Type indicator for the immediately following argument
             (<code>newValue</code>).

        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>newValue </code>
        <td> The new value the property gets set to.






        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;setRexxNullString&quot;</code>
        <td colspan="2">Sets the field {@link #null4Rexx} to the string which serves
                        as the representation for <code>null</code>.
                        <ul>
                        <li>The Java side will return this value to Rexx to indicate a Java
                            <code>null</code> (&quot;no value&quot;). This conversion is
                            done in method {@link #makeResultString(Object o)}.

                        <li>The Rexx side can use this string for
                            an argument for which no value is supplied.
                            This option is available in addition to the standard Rexx option
                            of just leaving the missing argument empty. The conversion of
                            Rexx arguments to Java is done in
                            {@link #convFromRexx(String type, String value)}.
                        </ul>


        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>newString </code>
        <td> Mandatory, the new string to be used to indicate a Java
            <code>null</code>.





        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;sleep&quot;</code>

        <td colspan="2">Sleeps <code>time2sleep</code> seconds before returning.


        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code> time2sleep </code>
        <td align="left"> Mandatory, indicates seconds to sleep before returning. <code>time2sleep</code>.
                        The sleeping occurs with an attempted resolution of milliseconds,
                        being calculated like:
                        <code> (long) ((double)time2sleep*1000+0.5d)</code>, e.g. <br>
                   <ul>
                   <li><code>3</code> (three seconds, 3000 msec),
                   <li><code>600</code> (600 seconds, i.e. 10 minutes, 600000 msec),
                   <li><code>0.5</code> (5/10 second, i.e. half a second, 500 msec),
                   <li><code>0.01</code> (1/100 second, 10 msec),
                   <li><code>0.001</code> (1/1000 second,  1 msec),
                   <li><code>0.0005</code> (rounded up, ie. 1/1000 second, 1 msec),
                   <li><code>0.0004</code> (rounded down, ie. 0/1000 second, 0 msec).
                   </ul>

                   <p><em>Hint:</em> If available, use Rexx' <code>SysSleep()</code> function
                   instead (it is usually more exact).




        <!-- ------------------------------------------------------- -->
        <tr class="TableHeadingColor"><!-- table row -->
        <td> <code>&quot;unregisterBean&quot; </code>
        <td colspan="2">Unregisters an object from the BSF manager's
                        object registry.
                        <br>Returns the former beanName of the just unregistered object.


        <tr class="TableRowColor"><!-- table row -->
        <td>
        <td align="right"> <code>beanName </code>
        <td> Mandatory, name of bean (Java object) to be unregistered.




        </table>
        <p>
      *
      *  @return A Rexx string or <code>null</code>.
      *
      */

    public String javaCallBSF (String args[])  throws BSFException
    {
       // determine which function to invoke

       int choice = 0;

            if (args[0].equalsIgnoreCase( STRING_INVOKE              )) choice = INVOKE               ;
       else if (args[0].equalsIgnoreCase( STRING_REGISTER_BEAN       )) choice = REGISTER_BEAN        ;
       else if (args[0].equalsIgnoreCase( STRING_LOOKUP_BEAN         )) choice = LOOKUP_BEAN          ;
       else if (args[0].equalsIgnoreCase( STRING_UNREGISTER_BEAN     )) choice = UNREGISTER_BEAN      ;

       else if (args[0].equalsIgnoreCase( STRING_ADD_EVENT_LISTENER  )) choice = ADD_EVENT_LISTENER   ;
       else if (args[0].equalsIgnoreCase( STRING_POLL_EVENT_TEXT     )) choice = POLL_EVENT_TEXT      ;
       else if (args[0].equalsIgnoreCase( STRING_POST_EVENT_TEXT     )) choice = POST_EVENT_TEXT      ;

       else if (args[0].equalsIgnoreCase( STRING_GET_STATIC_VALUE    )) choice = GET_STATIC_VALUE     ;
       else if (args[0].equalsIgnoreCase( STRING_GET_FIELD_VALUE     )) choice = GET_FIELD_VALUE      ;

       else if (args[0].equalsIgnoreCase( STRING_EXIT                )) choice = EXIT                 ;

       else if (args[0].equalsIgnoreCase( STRING_SET_FIELD_VALUE     )) choice = SET_FIELD_VALUE      ;
       else if (args[0].equalsIgnoreCase( STRING_ARRAY_AT            )) choice = ARRAY_AT             ;
       else if (args[0].equalsIgnoreCase( STRING_ARRAY_LENGTH        )) choice = ARRAY_LENGTH         ;
       else if (args[0].equalsIgnoreCase( STRING_ARRAY_PUT           )) choice = ARRAY_PUT            ;

       else if (args[0].equalsIgnoreCase( STRING_GET_PROPERTY_VALUE  )) choice = GET_PROPERTY_VALUE   ;
       else if (args[0].equalsIgnoreCase( STRING_SET_PROPERTY_VALUE  )) choice = SET_PROPERTY_VALUE   ;

       else if (args[0].equalsIgnoreCase( STRING_SET_REXX_NULL_STRING)) choice = SET_REXX_NULL_STRING ;
       else if (args[0].equalsIgnoreCase( STRING_SLEEP               )) choice = SLEEP                ;



        // ==================================================================
        // ==================================================================

       switch (choice)
       {
          case ADD_EVENT_LISTENER :
                  {
                  /* ********************************************************
                   * call BSF 'addEventListener', beanName, eventSetName, filter, script
                   *
                   * - beanName: the bean that fires the event
                   * - eventSetName: the set the event belongs to
                   * - filter: the actual event
                   * - script: the script to be run, if the event fires
                   *********************************************************/
                      if(args.length!=5)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+" invalid # of args; usage: call BSF " +
                              "'"+args[0]+"', beanName, eventSetName, filter, script)");
                      }

                      Object bean = mgr.lookupBean(args[1]);

                      if(bean==null)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": object '"+args[1]+"' not registered");
                      }

                      args[3] = args[3].equals("") ? null : args[3];
                      try
                      {
                          EngineUtils.addEventListener(bean, args[2], args[3],
                                                       RexxEngine, mgr, EVENT_TEXT,
                                                       0, 0, args[4]);
                          return "1";   // return .true
                      }
                      catch (BSFException e)
                      {
                          e.printStackTrace ();
                          System.err.println('"'+args[0]+'"'+": could not add 'eventText', got BSF exception: " + e.getMessage ());
                      }
                  }
        // ==================================================================

          case ARRAY_AT           :
                  {
                  /* ********************************************************
                   * value = BSF( 'arrayAt', arrayObject, idx1 [, idx2 [, idx3 [, idx4 [, idx5]]]] )
                   *
                   * - arrayObject:   array to be worked upon
                   * - idx1 ... idx5: index values for arrays up to five dimenstion
                   *********************************************************/
                      if((args.length<3) || (args.length>7))
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+" invalid # of args; usage: value = BSF( " +
                                  "'"+args[0]+"', arrayObject,  idx1 [, idx2 [, idx3 [, idx4 [, idx5]]]] )");
                      }

                      Object arrayObj = mgr.lookupBean( args[1] );        // a registered array object?
                      if (arrayObj == null)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+" array object ["+args[1]+"] not registered!");
                      }

                      Object o=null;

                      switch (args.length)
                      {
                         case 3:
                                  o = AccessArrayUtil.at( (Object []) arrayObj,
                                                                     Integer.parseInt(args[2])
                                                           );
                            break;

                         case 4:
                                  o = AccessArrayUtil.at( (Object [][]) arrayObj,
                                                                     Integer.parseInt(args[2]),
                                                                     Integer.parseInt(args[3])
                                                           );
                            break;

                         case 5:
                                  o = AccessArrayUtil.at( (Object [][][]) arrayObj,
                                                                     Integer.parseInt(args[2]),
                                                                     Integer.parseInt(args[3]),
                                                                     Integer.parseInt(args[4])
                                                           );
                            break;

                         case 6:
                                  o = AccessArrayUtil.at( (Object [][][][]) arrayObj,
                                                                     Integer.parseInt(args[2]),
                                                                     Integer.parseInt(args[3]),
                                                                     Integer.parseInt(args[4]),
                                                                     Integer.parseInt(args[5])
                                                           );
                            break;

                         case 7:
                                  o = AccessArrayUtil.at( (Object [][][][][]) arrayObj,
                                                                     Integer.parseInt(args[2]),
                                                                     Integer.parseInt(args[3]),
                                                                     Integer.parseInt(args[4]),
                                                                     Integer.parseInt(args[5]),
                                                                     Integer.parseInt(args[6])
                                                           );
                            break;
                      }


                      if (o!=null)
                      {
                         return makeResultString(o);
                      }
                  }
             break;
        // ==================================================================

          case ARRAY_LENGTH       :
                  {
                  /* ********************************************************
                   * value = BSF( 'arrayLength', arrayObject )
                   * returns the value of the array field 'length'
                   *
                   * - arrayObject:   array to be worked upon
                   *
                   *********************************************************/
                      if (args.length!=2)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+" invalid # of args; usage: value = BSF( " +
                                  "'"+args[0]+"', arrayObject )");
                      }
                      Object arrayObj = mgr.lookupBean( args[1] );        // a registered array object ?
                      int    num      = java.lang.reflect.Array.getLength( mgr.lookupBean( args[1] ) ) ;
                     return makeResultString ( new Integer(num) );
                  }
        // ==================================================================

          case ARRAY_PUT          :
                  {
                  /* ********************************************************
                   * value = BSF( 'arrayPut', arrayObject, "argType", "newValue", idx1 [, idx2 [, idx3 [, idx4 [, idx5]]]] )
                   *
                   * - arrayObject:   array to be worked upon
                   * - argType:       type of "newValue"
                   * - newValue:      new value to set array element to
                   * - idx1 ... idx5: index values for arrays up to five dimenstion
                   *********************************************************/
                      if((args.length<5) || (args.length>9))
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+" invalid # of args; usage: value = BSF( " +
                                  "'"+args[0]+"', arrayObject,  argType, newValue, idx1 [, idx2 [, idx3 [, idx4 [, idx5]]]] )");
                      }

                      Object arrayObj = mgr.lookupBean( args[1] );        // a registered array object ?
                      if (arrayObj == null)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+" array object ["+args[1]+"] not registered!");
                      }

                      Object o=null;

                      Object o_nv = convFromRexx( args[2], args[3] );     // create Java object

                      switch (args.length)
                      {
                         case 5:
                                      AccessArrayUtil.put( (Object []) arrayObj,
                                                                     o_nv,
                                                                     Integer.parseInt(args[4])
                                                           );
                            break;

                         case 6:
                                      AccessArrayUtil.put( (Object [][]) arrayObj,
                                                                     o_nv,
                                                                     Integer.parseInt(args[4]),
                                                                     Integer.parseInt(args[5])
                                                           );
                            break;

                         case 7:
                                      AccessArrayUtil.put( (Object [][][]) arrayObj,
                                                                     o_nv,
                                                                     Integer.parseInt(args[4]),
                                                                     Integer.parseInt(args[5]),
                                                                     Integer.parseInt(args[6])
                                                           );
                            break;

                         case 8:
                                      AccessArrayUtil.put( (Object [][][][]) arrayObj,
                                                                     o_nv,
                                                                     Integer.parseInt(args[4]),
                                                                     Integer.parseInt(args[5]),
                                                                     Integer.parseInt(args[6]),
                                                                     Integer.parseInt(args[7])
                                                           );
                            break;

                         case 9:
                                      AccessArrayUtil.put( (Object [][][][][]) arrayObj,
                                                                     o_nv,
                                                                     Integer.parseInt(args[4]),
                                                                     Integer.parseInt(args[5]),
                                                                     Integer.parseInt(args[6]),
                                                                     Integer.parseInt(args[7]),
                                                                     Integer.parseInt(args[8])
                                                           );
                            break;
                      }
                  }
             break;
        // ==================================================================

          case EXIT               :
                  {
                  /* ********************************************************
                   * call BSF 'exit' [, return_value [, time2sleep] ]
                   * terminates the JVM; returns the string "SHUTDOWN, REXX !"
                   * - retVal : optional return value
                   * - msecs  : optional msecs to sleep before terminating the JVM
                   *********************************************************/
                      int  rc=0;                  // return code
                      long msecs2sleep=100l;      // msecs to sleep (default: 1/10 sec)

                      if (args.length > 1)
                      {
                         rc=Integer.parseInt(args[1]);    // get return code, if supplied
                                                          // get milliseconds to sleep
                         if (args.length > 2) msecs2sleep = Long.parseLong(args[2]);
                      }
                          // create and start the delayed exit thread
                      new Thread( new ExitDelayed(rc, msecs2sleep) ) .start();
                      return "SHUTDOWN, REXX !";  // indicate to Rexx what to do ... ;)
                  }
        // ==================================================================

          case GET_FIELD_VALUE    :
          case GET_PROPERTY_VALUE :
          case SET_FIELD_VALUE    :
          case SET_PROPERTY_VALUE :
                  {
                     /* ********************************************************
                      * object = BSF( 'getFieldValue', beanName, fieldName )
                      * object = BSF( 'setFieldValue', beanName, fieldName, argType, newValue )
                      * object = BSF( 'getPropertyValue', beanName, fieldName, index )
                      * object = BSF( 'setPropertyValue', beanName, fieldName, index, argType, newValue )
                      *
                      * - beanName: the bean to lookup
                      * - fieldName: the bean to lookup
                      * - returns:  the String rendering of the bean or null, if not found
                      *********************************************************/

                     String tmp = null;        // new 2001-04-25
                          if (choice==GET_FIELD_VALUE    && args.length != 3) tmp=    "fieldName";
                     else if (choice==SET_FIELD_VALUE    && args.length != 5) tmp=    "fieldName, newValueType, newValue";
                     else if (choice==GET_PROPERTY_VALUE && (args.length!=3 && args.length!=4)) tmp= "propertyName[, index]";
                     else if (choice==SET_PROPERTY_VALUE && args.length != 6) tmp= "propertyName, index, newValueType, newValue";

                     if (tmp != null)        // wrong number of arguments
                     {
                         throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                  '"'+args[0]+'"'+": wrong number of arguments ("+args.length+");"
                                     +" usage: value=BSF("+args[0]+", beanName, " +tmp+" ).");
                     }

                     Object o = mgr.lookupBean(args[1]);

                     if (o==null)
                     {
                         throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                  '"'+args[0]+'"'+": bean '"+args[1]+"' not registered.");
                     }

                     try
                     {
                         Bean    bean  = null;
                         Integer index = null;

                         if (choice==GET_FIELD_VALUE || choice==SET_FIELD_VALUE)
                         {           // get a field
                            bean=ReflectionUtils.getField(o, args[2]);       // try to get the value
                         }
                         else        // get a property
                         {
                            if ( args.length==4 && args[3]!=null && (!args[3].equals("")) )
                                     index=new Integer(args[3]);            // get Integer from String

                            bean=ReflectionUtils.getProperty(o, args[2], index);
                         }

                         if (choice==GET_FIELD_VALUE || choice==GET_PROPERTY_VALUE)
                            return makeResultString(bean.value);             // return whatever we got

                         try         // now set the field/property to the new value
                         {
                             if (glob_tcr == null) // no TypeConvertorRegistry instance yet?
                             {
                                glob_tcr=new TypeConvertorRegistry();        // create an instance
                             }

                             if (choice==SET_FIELD_VALUE)    // normal field
                             {
                                 if (args[4]==null) bean.value=null;
                                 else               bean.value=convFromRexx(args[3], args[4]);

                                 ReflectionUtils.setField(o, args[2], bean, glob_tcr);
                             }
                             else
                             {
                                 if (args[5]==null) bean.value=null;
                                 else               bean.value=convFromRexx(args[4], args[5]);

                                 ReflectionUtils.setProperty(o, args[2], index, bean.value, bean.type, glob_tcr);
                             }

                             return args[4];       // return received value-string
                         }
                         catch (Exception e)
                         {
                            e.printStackTrace(System.err);

                            throw new BSFException (BSFException.REASON_EXECUTION_ERROR,
                                   '"'+args[0]+'"'+": exception while setting "
                                      +(choice==SET_FIELD_VALUE ? "field" : "property")
                                      +" ["+ args[2]+"] in object ["+args[1]+"] to ["+args[4]+"]");
                         }

                     }
                     catch (Exception e)
                     {
                        e.printStackTrace(System.err);

                        throw new BSFException (BSFException.REASON_EXECUTION_ERROR,
                               '"'+args[0]+'"'+": exception while accessing "
                                  +( (choice==GET_FIELD_VALUE || choice==SET_FIELD_VALUE) ?
                                     "field" : "property" )
                                  +" ["+args[2]+"] in object ["+args[1]+"].");
                     }
                  }
        // ==================================================================

          case GET_STATIC_VALUE   :
                  {
                  /* ********************************************************
                   * call BSF 'getStaticValue', className, fieldName
                   *
                   * gets the value of a static field of the given class or interface;
                   * does *not* instantiate the class (would not be possible for
                   * abstract classes and interfaces)
                   *
                   * className: name of class or interface to lookup
                   * fieldName: name of a public static field to lookup
                   *********************************************************/
                      if(args.length!=3)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": invalid # of args; usage: value = BSF( " +
                              "'"+args[0]+"', className, fieldName )");
                      }

                      boolean bError=false;
                      String  errTxt="";

                      Class cl=null;
                      Field f=null;

                      try   { cl=Class.forName(args[1]); }// get class object
                      catch (ClassNotFoundException e) {
                          bError=true;
                          errTxt="class '"+args[1]+"' not found";
                      }

                      if (!bError)
                      {
                         try { f = cl.getField(args[2]); }// get the field object
                         catch (NoSuchFieldException e) {
                             bError=true;
                             errTxt="class '"+args[1]+"', field '"+args[2]+"' not found";
                         }
                      }

                      if (!bError)        // got a field object, now check whether public & static
                      {
                         int modifiers=f.getModifiers();          // get the modifiers
                         if ( (modifiers & Modifier.PUBLIC) == 0 )
                         {
                            bError=true;
                            errTxt="class '"+args[1]+"', field '"+args[2]+"' not PUBLIC";
                         }
                         else if ( (modifiers & Modifier.STATIC) == 0 )
                         {  bError=true;
                            errTxt="class '"+args[1]+"', field '"+args[2]+"' PUBLIC, but not STATIC";
                         }
                         else             // o.k., now what?
                         {                // get the value as an Object using the class object as object
                            try { return makeResultString( f.get( cl ) ); }
                            catch (IllegalAccessException e) {
                                  e.printStackTrace(System.err);
                            }
                         }
                      }

                          // o.k., if arriving here, we're in trouble, i.e. an error occured !
                      throw new BSFException (BSFException.REASON_EXECUTION_ERROR, '"'+args[0]+'"'+": "+errTxt+"!");
                  }
        // ==================================================================

          case INVOKE             :
                  {
                  /* ********************************************************
                   * value = BSF( 'invoke', [beanName], function [, argType, arg]... )
                   *
                   * - beanName: the bean whose method is to be invoked
                   * - function: the function's name
                   * - argType: the type of an argument
                   * - arg: the argument's value
                   *********************************************************/
                      if((args.length<3) | ((args.length-3)%2!=0))
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+" invalid # of args; usage: value = BSF( " +
                                  "'"+args[0]+"', beanName, function [, argType, arg]... )");
                      }
                      Object bean = mgr.lookupBean(args[1]);
                      if(bean==null)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": object '"+args[1]+"' not registered");
                      }

                      //convert function-arguments to the correct type
                      Object funcArgs[] = new Object[(args.length-3)/2];
                      if(args.length>3)
                      {
                          for(int i=3, j=0; i<args.length; i+=2, j++)
                          {
                                  // convert arguments to Java type
                              funcArgs[j] = convFromRexx( args[i], args[i+1]);
                          }
                      }

                      // find correct method name
                      Class c = bean.getClass();
                      Method[] m = c.getMethods();
                      for(int i=0; i<m.length; i++)
                      {
                          if(args[2].equalsIgnoreCase(m[i].getName()))
                          {
                              args[2]=m[i].getName();
                              i=m.length;
                          }
                      }

                      // call the function
                      Object result;
                      try
                      {
                          result = EngineUtils.callBeanMethod(bean, args[2], funcArgs);
                          if (result!=null)
                          {
                             return makeResultString(result);
                          }
                      }
                      catch (Exception e) {    // no method found?
                          e.printStackTrace ();
                          System.err.println('"'+args[0]+'"'+": got exception [" + e.getMessage ()+"].");

                             throw new BSFException (BSFException.REASON_EXECUTION_ERROR,
                                      '"'+args[0]+'"'+": object '"+args[1]+"' - method ["+args[2]+"], method not found!" );
                      }
                  }
             break;
        // ==================================================================

          case LOOKUP_BEAN        :
                  {
                  /* ********************************************************
                   * object = BSF( 'lookup', beanName )
                   *
                   * - beanName: the bean to lookup
                   * - returns:  the String rendering of the bean or null, if not found
                   *********************************************************/

                      if (args.length!=2)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+" invalid # of args; usage: value = BSF( " +
                                  "'"+args[0]+"', beanName )");
                      }

                      Object tmp = mgr.lookupBean(args[1]);
                      if (tmp!=null)
                      {
                         return makeResultString(tmp);
                      }
                  }
             break;
        // ==================================================================

          case POLL_EVENT_TEXT    :
                  {
                  /* ********************************************************
                   * call BSF 'pollEventText' [timeout]
                   *
                   * timeout: time in msec to wait for receiving an eventText
                   *          before returning to Rexx (this way using Java's
                   *          locking mechanism and waiting without a busy loop)
                   *********************************************************/
                      long maxWait=0;           // wait forever
                      if (args.length>1) maxWait=Long.parseLong(args[1]); // get maxWaitTime

                      try
                         {
                            return makeResultString(eventTextList.get(maxWait));
                         }
                      catch (java.lang.InterruptedException e)
                         {
                            e.printStackTrace(System.err);
                           throw new BSFException (BSFException.REASON_EXECUTION_ERROR,
                                    '"'+args[0]+'"'+": aborting...");
                         }
                  }
        // ==================================================================

          case POST_EVENT_TEXT    :
                  {
                  /* ********************************************************
                   * call BSF 'postEventText', eventText [, priority]
                   *
                   * eventText: eventText to be added to the "eventTextList"
                   * priority:  priority level, 0=low, 1=normal (default), 2=high ("alarm level")
                   *********************************************************/
                      if(args.length>3)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": invalid # of args; usage: value = BSF( " +
                              "'"+args[0]+"', eventText [, priority])");
                      }

                      int priority=1;     // default to normal priority

                      if (args.length==3) // priority given ?
                      {
                         priority=Integer.parseInt( args[2] );
                         if (priority<0 || priority>2) priority = 1;
                      }
                      eventTextList.put((Object) args[1], priority);
                      return args[1];
                  }
        // ==================================================================

          case REGISTER_BEAN      :
                  {
                  /* ********************************************************
                   * beanName = BSF( 'registerBean', beanName, beanType [, argType, arg]... )
                   *
                   * - beanName: the bean's name, optional
                   * - beanType: the bean's type
                   * - argType: the type of a constructor argument
                   * - arg: the argument's value
                   *********************************************************/
                      if((args.length<3) | ((args.length-3)%2!=0))
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": invalid # of args; usage: beanName=BSF( " +
                                  "'"+args[0]+"', [beanName], beanType [, argType, arg]... )");
                      }

                      //convert arguments to the correct type
                      Object funcArgs[] = new Object[(args.length-3)/2];
                      if(args.length>3)
                      {
                          char type;
                          for(int i=3, j=0; i<args.length; i+=2, j++)
                          {
                                  // convert arguments to Java type
                              funcArgs[j] = convFromRexx( args[i], args[i+1]);
                          }
                      }

                      // register the object
                      try {

                          Object bean     = EngineUtils.createBean(args[2],funcArgs);

                          String beanName = (String) convFromRexx("STring", args[1]);

                          if (beanName==null || beanName.equals(""))
                          {  // need to create a unique beanName
                             beanName=""+ bean.getClass().getName() + '@'
                                        + Integer.toHexString( bean.hashCode() );
                          }

                          // take care of ref-counters
                          int refCount    = 1;                            // ref-Counter
                          Integer i1 = (Integer) orxReferences.get( beanName );// is object already registered?
                          if (i1 != null)                                 // increase its reference counter
                          {
                             refCount = i1.intValue()+1;
                          }
                          orxReferences.put(beanName, new Integer(refCount));

                          // new object is always put into the Hashtable (replaces an existing value)
                          mgr.registerBean(beanName, bean);

                          return beanName;        // return beanName for the caller

                      }
                      catch (BSFException e)
                      {
                          e.printStackTrace ();

                          throw new BSFException (BSFException.REASON_EXECUTION_ERROR,
                                   '"'+args[0]+'"'+": could not create a bean from instantiating '"+
                                   args[2]+"'.");
                      }
                  }
        // ==================================================================

          case UNREGISTER_BEAN    :
                  {
                  /* ********************************************************
                   * call BSF 'unregisterBean', beanName
                   *
                   * - beanName: the bean to unregister
                   *********************************************************/
                      if(args.length!=2)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": invalid # of args; usage: call BSF " +
                              "'"+args[0]+"', beanName");
                      }

                      // take care of ref-counters
                      Integer i1 = (Integer) orxReferences.get(args[1]);    // get refCount-value
                      if (i1 != null)                                     // increase its reference counter
                      {
                         int refCount = i1.intValue()-1;  // get and decrease refCount

                         if (refCount > 0)                // still references on the (Object) Rexx side
                         {
                             orxReferences.put(args[1], new Integer(refCount));
                         }
                         else                             // no more references on the (Object) Rexx side
                         {                                // safe to remove Java object
                             orxReferences.remove(args[1]);
                             mgr.unregisterBean(args[1]);
                         }
                         return args[1];
                      }
                  }
             break;
        // ==================================================================

          case SET_REXX_NULL_STRING :
                  {
                  /* ********************************************************
                   * call BSF 'setRexxNullString', newString
                   *
                   * - newString: string to use for indicating "null" to/by Rexx
                   *              (default is the string ".NIL" in field "null4Rexx"
                   *********************************************************/
                      if(args.length!=2 || args[1]==null)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": invalid arguments; usage: call BSF " +
                              "'"+args[0]+"', newString");
                      }
                      null4Rexx=args[1];        // set new value
                      return args[1];
                  }


        // ==================================================================

          case SLEEP :  // meant for Regina and other Rexxes which don't have a SysSleep() by default
                  {
                  /* ********************************************************
                   * call BSF 'sleep', time2sleep
                   *
                   * - time2sleep: decimal number of seconds to sleep, e.g. '10' (ten seconds),
                   *               '0.5' (half a second), '0.01' (1/100 second), '600' (10 minutes)
                   *********************************************************/

                      if(args.length!=2 || args[1]==null)
                      {
                          throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": invalid arguments; usage: call BSF " +
                              "'"+args[0]+"', time2sleep");
                      }

                      long sleepTime = 0l;

                      try {   // convert received string into a long (rounded up)
                              sleepTime = (long) ((new java.math.BigDecimal(args[1])).doubleValue()*1000+0.5d);
                          }
                      catch (Exception e)
                          {
                              throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                   '"'+args[0]+'"'+": argument 'time2sleep', value '"+args[1]+"' not numeric");
                           }

                      Thread thisThread = Thread.currentThread(); // get current Thread
                      try {
                         thisThread.sleep( sleepTime );   // sleep the indicated time
                      }
                      catch (Exception e)
                      {
                         e.printStackTrace();
                      }

                      break;
                  }



        // ==================================================================
          default:
                  throw new BSFException (BSFException.REASON_EXECUTION_ERROR,
                           "'"+args[0]+"': unknown function name (no such function implemented).");
       }
        // ==================================================================


        return null4Rexx;       // return the Rexx string representing explicitly "null"
    }







    /** Converts the string from Rexx to the indicated type. If
      * a type 'O' is indicated and the value for it is an empty string,
      * then <code>null</code> is returned for it.

      * @param type one of
                    &quot;<strong>BO</strong>olean&quot; (i.e. '0' or '1'),
                    &quot;<strong>BY</strong>te&quot;,
                    &quot;<strong>C</strong>har&quot;,
                    &quot;<strong>D</strong>ouble&quot;,
                    &quot;<strong>F</strong>loat&quot;,
                    &quot;<strong>I</strong>nt&quot;,
                    &quot;<strong>L</strong>ong&quot;,
                    &quot;<strong>O</strong>bject&quot; (Object, i.e. a registered bean),
                    &quot;<strong>SH</strong>ort&quot;, and
                    &quot;<strong>ST</strong>ring&quot;.

      * @param value the value from Rexx (a string) to be converted to the
               Java type.
      *
      * @return  the converted value.
      */
    private Object convFromRexx(String type, String value) throws BSFException
    {
        if (value==null) return null;

         if (value.equals(null4Rexx))   // Rexx-String indicating "null" ?
            return null;


         switch (Character.toUpperCase(type.charAt(0)) )
         {

             case 'S':
                        if (type.length() == 1) break;    // leave switch
                        switch (Character.toUpperCase(type.charAt(1)))
                        {
                           case 'T':    // String
                                     return value;

                           case 'H':    // Short
                                     return new Short( value );

                           default:  break;     // unknown type
                        }

             case 'O':  // no object indicated, hence return null
                        if (value.equals("")) return null;

                        Object tmp;
                        tmp = mgr.lookupBean(value);
                        if (tmp==null){
                            throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
                                "Bean ["+value+"] not registered.");
                        }
                        return tmp;

             case 'I':  return new Integer      (value);
             case 'C':  return new Character    (value.charAt(0));

             case 'B':  // need second character
                        if (type.length() == 1) break;    // leave switch
                        switch (Character.toUpperCase(type.charAt(1)))
                        {
                           case 'O':    // Boolean
                                     return new Boolean( value.equals("1") );

                           case 'Y':    // Byte
                                     return new Byte( value );

                           default:  break;     // unknown type
                        }


             case 'F':  return new Float        (value);
             case 'L':  return new Long         (value);
             case 'D':  return new Double       (value);

         }
         throw new BSFException (BSFException.REASON_INVALID_ARGUMENT,
             "unknown argType ["+type+"], with value ["+value+"].");
    }





    /** This method determines what String content to return.
      *
      *  @param o the object which should get returned as a string to Rexx.
      *
      *  @return  a String rendering of the primitive types and String.
      *           Otherwise create a unique bean name, register the object
      *           under it and return the bean name. If <code>null</code>,
      *           then the string of {@link #null4Rexx} is returned to Rexx.
      */
    private String makeResultString(Object o)
    {
       if (o==null)
          return null4Rexx;                     // return the Rexx-String representing "null"

       Class cl = o.getClass();

       if (cl==String.class)
       {
          return (String) o;
       }

       else if (cl==Boolean.class )
       {
          return ( ((Boolean) o).booleanValue() ? "1" : "0");     // return boolean value
       }


       else if (    cl.isPrimitive() ||
                cl==Integer.class    || cl==Character.class  ||
                cl==Long.class       ||
                cl==Float.class      || cl==Double.class     ||
                cl==Byte.class       || cl==Short.class
               )
       {
          return o.toString();  // o.k.
       }

                // an Object, register it as a bean, so it becomes
                // possible to refer to from Rexx as well
       String beanName = "" + o.getClass().getName() + '@'
                            + Integer.toHexString( o.hashCode() );

       Object tmp = mgr.lookupBean( beanName );         // already defined?

       // take care of ref-counters
       int refCount    = 1;                             // ref-Counter
       Integer i1 = (Integer) orxReferences.get( beanName ); // is object already registered?
       if (i1 != null)                                  // increase its reference counter
       {
          refCount = i1.intValue()+1;
       }
       orxReferences.put(beanName, new Integer(refCount));

       if (tmp != null) return beanName;                // if so, return beanName

       mgr.registerBean( beanName, o ); // register the object under this new beanName
       return beanName;                 // return beanName for the caller
    }



   /** Class to exit the JVM, will be executed concurrently, sleeps and then
     * <code>calls System.exit(exit_number)</code>. This allows the Rexx side
       to gain time to shutdown properly.
     */
   class ExitDelayed implements Runnable
   {
         /** Holds the return value to be returned.             */
         int exitCode=0;

         /** Holds the time in milliseconds to wait before terminating the virtual machine.
             This should allow Rexx time to shutdown properly.  */
         long sleepTime=100l;

         /** Saves the <code>exitCode</code>. */
         ExitDelayed (int exitCode, long sleepTime)
         {
            this.exitCode  = exitCode;  // save exitCode
            this.sleepTime = sleepTime; // save time to sleep before terminating the JVM
         }

         /** This makes this thread runnable. Will wait {@link #sleepTime} and
           * terminates the Java virtual machine with {@link #exitCode}.
           */
         public void run() // throws InterruptedException
         {
            Thread thisThread = Thread.currentThread(); // get current Thread
            try {
               mgr.terminate();         // let the BSF manager "terminate gracefully"

               thisThread.sleep( sleepTime );   // sleep the indicated time
            }
            catch (InterruptedException e)
            {
               e.printStackTrace();
            }
            finally                     // in any case, kill the JVM!
            {
              System.exit(exitCode);    // now kill JVM
            }
         }
   }




    /** Inner class to implement a Synchronized ReaderWriter, where a
      * read on an empty Vector blocks the read, until a write occurs (with optional timeout).
      */
    protected class SyncPutGet
    {
        /** Vector to store the text sent by the eventListeners. */
        private Vector eventTextVector     = new Vector();      // normal priority
        private Vector eventTextVectorLow  = new Vector();      // low ("batch") priority
        private Vector eventTextVectorHigh = new Vector();      // high ("alarm") priority


        /** Get an object from the vector. If empty, block for the
          * given time.
          *
          * @param millis time to wait in milliseconds, if 0 waits until an object becomes available.
          *
          * @return the first object from the vector or <code>null</code>, if
          *         empty.
          */
        synchronized Object get (long millis) throws java.lang.InterruptedException
        {
            if ( eventTextVector    .isEmpty() &&
                 eventTextVectorLow .isEmpty() &&
                 eventTextVectorHigh.isEmpty()    )     // empty, block until filled
            {
               wait(millis);
            }

            if (eventTextVector    .isEmpty() &&
                eventTextVectorLow .isEmpty() &&
                eventTextVectorHigh.isEmpty()    )     // empty, return null
            {
                return null;    // awakened due to time-out?
            }

            Object o;
                // return the eventText in the order: High-Normal-Batch
            if ( ! eventTextVectorHigh.isEmpty())       // Highest priority!
            {
                // for supporting JRE 1.1.8, ---rgf, 2001-05-26
               o=eventTextVectorHigh.firstElement();
                 eventTextVectorHigh.removeElementAt(0);
            }

            else if ( ! eventTextVector.isEmpty() )     // Normal priority
            {
                // for supporting JRE 1.1.8, ---rgf, 2001-05-26
               o=eventTextVector.firstElement();
                 eventTextVector.removeElementAt(0);
            }

            else   // default: now lowest priority's turn
            {
                // for supporting JRE 1.1.8, ---rgf, 2001-05-26
               o=eventTextVectorLow.firstElement();
                 eventTextVectorLow.removeElementAt(0);
            }

            return o;
        }

        /** Adds an object to the vector and makes sure that waiting threads
          * are notified.
          *
          * @param o object to add to the vector.
          *
          * @param priority an integer value indicating the priority of the posted
          *        event, one of:

          *        <p><ul>
                   <li>&quot;<code>2</code>&quot;: high ('alarm level') priority.
                   <li>&quot;<code>1</code>&quot;: normal (<strong>default</strong>) priority, and
                   <li>&quot;<code>0</code>&quot;: low ('batch level') priority,
                   </ul>
          *
          */
        synchronized void put (Object o, int priority)
        {
            switch (priority)
            {
               case  2:         // add the element to the high priority vector
                           eventTextVectorHigh.addElement(o);   // changed to addElement() for JRE 1.1.8, ---rgf
                  break;

               case  0:         // add the element to the low priority vector
                           eventTextVectorLow.addElement(o);    // changed to addElement() for JRE 1.1.8, ---rgf
                  break;

               case  1:         // add the element to the normal priority vector
               default:
                           eventTextVector.addElement(o);       // changed to addElement() for JRE 1.1.8, ---rgf
                  break;
            }

            notifyAll();        // now notify all
        }
    }
}
/*
javah -jni  com.ibm.bsf.engines.rexx.RexxAndJava
javap -s -p com.ibm.bsf.engines.rexx.RexxAndJava
*/
