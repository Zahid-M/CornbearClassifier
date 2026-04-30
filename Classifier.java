import java.io.*;
import java.util.*;
//Zahid Mannan
//3/6/2026
//CSE 123
//TA: Kuhu
//P3- Cornbears classifier

//This class is a classifier for text based data. It can be created from file input or textblocks.
//This classifier can train with multiple data points and classify new inputs. 
public class Classifier 
{

    private ClassifierNode root;

    //Behavior:
    //Creates a classifier by reading data from a scanner.
    //Exceptions:
    //IllegalArgumentException - thrown when the parameter(input) is null
    //IllegalStateException - thrown if the result is empty
    //Parameters:
    //input - the given Scanner connected to the file input
    public Classifier(Scanner input) 
    {
        if (input == null)
        {
            throw new IllegalArgumentException("provided input is null");
        }
        root = buildBinaryTree(input);
        if (root == null)
        {
            throw new IllegalStateException("empty tree");
        }
    }

    //Behavior:
    //Creates a classifier from a list of training data and corresponding labels
    //Exceptions:
    //IllegalArgumentException - thrown if either of the parameters (data, labels) are null 
    //or empty or have a differing size
    //Parameters:
    //data - the list of TextBlock representing training data
    //labels - the list of string represening the labels corresponding to the data
    public Classifier(List<TextBlock> data, List<String> labels) 
    {
        if (data == null || labels == null)
        {
            throw new IllegalArgumentException("null parameters");
        }
        if (data.size() != labels.size())
        {
            throw new IllegalArgumentException("parameters cannot have differing size");
        }
        if(data.isEmpty() || labels.isEmpty())
        {
            throw new IllegalArgumentException("parameters cannot be empty");
        }
        root = new ClassifierNode(null, 0, labels.get(0), data.get(0));
        for (int i = 1; i < data.size(); i++)
        {
            root = trainTree(root, data.get(i), labels.get(i));
        }
    }

    //Behavior:
    //Trains the classifier by adding new data and its label.   
    //Exceptions:
    //None
    //Returns:
    //ClassifierNode - the root of the new updated tree 
    //Parameters:
    //node - the node from which the tree will be built on
    //newData - TextBlock containing the new data for the tree
    //newLabel - the String containing the associated new label
    private ClassifierNode trainTree(ClassifierNode node, TextBlock newData, String newLabel)
    {
        if (node.label != null)
        {
            if(node.label.equals(newLabel))
            {
                return node;
            }
            String feature = node.data.findBiggestDifference(newData);
            double oldValue = node.data.get(feature);
            double newValue = newData.get(feature);
            double threshold = midpoint(oldValue, newValue);
            ClassifierNode decision = new ClassifierNode(feature, threshold, null, null);
            if(newValue < threshold)
            {
                decision.leftNode = new ClassifierNode(null, 0, newLabel, newData);
                decision.rightNode = node;
            }
            else
            {
                decision.rightNode = new ClassifierNode(null, 0, newLabel, newData);
                decision.leftNode = node;
            }
            return decision;
        }
        if(newData.get(node.feature) < node.threshold)
        {
            node.leftNode = trainTree(node.leftNode, newData, newLabel);
        }
        else
        {
            node.rightNode = trainTree(node.rightNode, newData, newLabel);
        }
        return node;
    }

    //Behavior:
    //Builds a binary decision tree from a scanner connected to the file
    //Exceptions:
    //none
    //Returns:
    //ClassifierNode - the root of the created tree
    //Parameters:
    //input - the given Scanner connected to the file input
    private ClassifierNode buildBinaryTree(Scanner input)
    {
        if (!input.hasNextLine())
        {
            return null;
        }
        String currentLine = input.nextLine();
        if(currentLine.startsWith("Feature: "))
        {
            String feature = currentLine.substring("Feature: ".length());
            double threshold = Double.parseDouble(input.nextLine().substring("Threshold: ".length()));
            ClassifierNode newNode = new ClassifierNode(feature, threshold, null, null);
            newNode.leftNode = buildBinaryTree(input);
            newNode.rightNode = buildBinaryTree(input);
            return newNode;
        }
        else
        {
            ClassifierNode leaf = new ClassifierNode(null, 0, currentLine, null);
            return leaf;
        }
    }

    //Behavior:
    //Classifies a textblock
    //Exceptions:
    //IllegalArgumentException - thrown when the parameter(input) is null
    //Returns:
    //String - label given to the input
    //Parameters:
    //input - the TextBlock being classified 
    public String classify(TextBlock input) 
    {
        if (input == null)
        {
            throw new IllegalArgumentException("empty input");
        }
        return classify(root, input);
    }

    //Behavior:
    //Classifies a TextBlock starting from the given node
    //Exceptions:
    //None
    //Returns:
    //String - label given to the input
    //Parameters:
    //node - current node in the tree
    //input - the TextBlock being classified 
    private String classify(ClassifierNode node, TextBlock input)
    {
        if (node.label != null)
        {
            return node.label;
        }
        if (input.get(node.feature) < node.threshold)
        {
            return classify(node.leftNode, input);
        }
        else
        {
            return classify(node.rightNode, input);
        }
    }

    //Behavior:
    //Saves the classifier to an output
    //Exceptions:
    //IllegalArgumentException - thrown when the parameter(output) is null
    //Parameters:
    //output - the Printstream the classifier is being saved to
    public void save(PrintStream output) 
    {
        if (output == null)
        {
            throw new IllegalArgumentException("output cannot be null");
        }
        save(root, output);
    }

    //Behavior:
    //Saves the classifier to an output starting from the given node
    //Exceptions:
    //None
    //Parameters:
    //node - current node in the tree
    //output - the Printstream the classifier is being saved to
    private void save(ClassifierNode node, PrintStream output) 
    {
        if(node.label != null)
        {
            output.println(node.label);
        }
        else
        {
            output.println("Feature: " + node.feature);
            output.println("Threshold: " + node.threshold);
            save(node.leftNode, output);
            save(node.rightNode, output);
        }
    }

    //This class represents a node in the classifier tree.
    //Nodes are either a decesion or a leaf node.
    private static class ClassifierNode 
    {
        public final String feature;
        public final double threshold;
        public final String label;
        public final TextBlock data;
        public ClassifierNode leftNode;
        public ClassifierNode rightNode;

        //Behavior:
        //Creates a ClassifierNode from the given features, threshold, label, and data
        //Exceptions:
        //None
        //Parameters:
        //feature - the string representing the feature of the node 
        //threshold - the double representing the threshold for a decesion node
        //label - the string representing the label of the node
        //data - the TextBlock containg the data associated with the node
        public ClassifierNode(String feature, double threshold, String label, TextBlock data)
        {
            this.feature = feature;
            this.threshold = threshold;
            this.label = label;
            this.data = data;
        }
    }


    ////////////////////////////////////////////////////////////////////
    // PROVIDED METHODS - **DO NOT MODIFY ANYTHING BELOW THIS LINE!** //
    ////////////////////////////////////////////////////////////////////

    // Helper method to calculate the midpoint of two provided doubles.
    private static double midpoint(double one, double two) {
        return Math.min(one, two) + (Math.abs(one - two) / 2.0);
    }

    // Behavior: Calculates the accuracy of this model on provided Lists of 
    //           testing 'data' and corresponding 'labels'. The label for a 
    //           datapoint at an index within 'data' should be found at the 
    //           same index within 'labels'.
    // Exceptions: IllegalArgumentException if the number of datapoints doesn't match the number 
    //             of provided labels
    // Returns: a map storing the classification accuracy for each of the encountered labels when
    //          classifying
    // Parameters: data - the list of TextBlock objects to classify. Should be non-null.
    //             labels - the list of expected labels for each TextBlock object. 
    //             Should be non-null.
    public Map<String, Double> calculateAccuracy(List<TextBlock> data, List<String> labels) {
        // Check to make sure the lists have the same size (each datapoint has an expected label)
        if (data.size() != labels.size()) {
            throw new IllegalArgumentException(
                    String.format("Length of provided data [%d] " +
                                    "doesn't match provided labels [%d]", 
                            data.size(), labels.size()));
        }

        // Create our total and correct maps for average calculation
        Map<String, Integer> labelToTotal = new HashMap<>();
        Map<String, Double> labelToCorrect = new HashMap<>();
        labelToTotal.put("Overall", 0);
        labelToCorrect.put("Overall", 0.0);

        for (int i = 0; i < data.size(); i++) {
            String result = classify(data.get(i));
            String label = labels.get(i);

            // Increment totals depending on resultant label
            labelToTotal.put(label, labelToTotal.getOrDefault(label, 0) + 1);
            labelToTotal.put("Overall", labelToTotal.get("Overall") + 1);
            if (result.equals(label)) {
                labelToCorrect.put(result, labelToCorrect.getOrDefault(result, 0.0) + 1);
                labelToCorrect.put("Overall", labelToCorrect.get("Overall") + 1);
            }
        }

        // Turn totals into accuracy percentage
        for (String label : labelToCorrect.keySet()) {
            labelToCorrect.put(label, labelToCorrect.get(label) / labelToTotal.get(label));
        }

        return labelToCorrect;
    }
}
