# 11-30-2026 10 am
Created github and reviewing the project. Will begin on making the b tree node class. working on the logic for the b tree.
functions:
create 
insert
search	
load	
print	
extract
# end 12:10pm
# 2:00 pm 
working on b tree algorithm to split the children.

while keys < 9, on the 10th node split the children
# end 2:30pm

# 8:50 pm
I will begin on the file implementation. I asked chatgpt to help me create a index file to use and test on my project. I will work on the readNode method. I made the files seperate because of the multiple public classes, and created a main file to run the interface.
# end 10 pm

# 12 1 11:50 am
I will begin to work on the header file. I think i misunderstood that i need to create the file then add node to said file. I have completed the header methods to write and create for the index file and added write node and read node for b tree to work with the index file.
I'm going to test what i have so far then, continue with the load and extract commands to work with csv files.
It's not specified if the commands should run on a loop or not, so I will add one for ease of use, and add a stop command. I forgot to add the print function, has been fixed.

I inserted 2 elements but the print says the tree is empty. I realized if a duplicate element is inserted, a message will print that it is already there.
functions:
create - works
insert
search	
load	
print	
extract
# end 1:30 pm
# 3:00 pm
testing insert method/algorithm. I get a duplicate error when a value hasnt been inserted, but it checked it after it was inserted so i have to fix it.